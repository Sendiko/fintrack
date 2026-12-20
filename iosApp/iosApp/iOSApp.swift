import SwiftUI
import UIKit
import PhotosUI
import UserNotifications
import Shared
#if canImport(FirebaseCore)
import FirebaseCore
#endif
#if canImport(FirebaseMessaging)
import FirebaseMessaging
#endif
#if canImport(FirebaseAuth)
import FirebaseAuth
#endif
#if canImport(GoogleSignIn)
import GoogleSignIn
#endif

final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate, PHPickerViewControllerDelegate {

    private var pendingPhotoCallback: ((PickedPhoto?) -> Void)?

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        #if canImport(FirebaseCore)
        FirebaseApp.configure()
        #endif

        configureSocialAuthBridge()
        configurePhotoPickerBridge()

        UNUserNotificationCenter.current().delegate = self
        UNUserNotificationCenter.current().requestAuthorization(
            options: [.alert, .badge, .sound]
        ) { _, _ in }

        // TODO(ios-signing): Remove simulator workaround once a paid Apple Developer account with APNs is configured.
        #if targetEnvironment(simulator)
        let simulatorId = UIDevice.current.identifierForVendor?.uuidString ?? "local"
        IosPushNotificationBridge.shared.onNewToken(token: "ios-simulator-dev-token-\(simulatorId)")
        #else
        application.registerForRemoteNotifications()
        #endif

        #if canImport(FirebaseMessaging)
        Messaging.messaging().delegate = self
        IosPushNotificationBridge.shared.onSubscribeToTopic = { topic in
            Messaging.messaging().subscribe(toTopic: topic)
        }
        IosPushNotificationBridge.shared.onUnsubscribeFromTopic = { topic in
            Messaging.messaging().unsubscribe(fromTopic: topic)
        }
        #endif

        return true
    }

    func application(
        _ app: UIApplication,
        open url: URL,
        options: [UIApplication.OpenURLOptionsKey: Any] = [:]
    ) -> Bool {
        #if canImport(GoogleSignIn)
        if GIDSignIn.sharedInstance.handle(url) {
            return true
        }
        #endif
        return false
    }

    private func configureSocialAuthBridge() {
        #if canImport(FirebaseAuth) && canImport(GoogleSignIn)
        IosSocialAuthBridge.shared.signInWithGoogle = { completion in
            DispatchQueue.main.async {
                guard let clientID = FirebaseApp.app()?.options.clientID,
                      !clientID.isEmpty else {
                    completion(nil, "Google Sign-In is not configured yet (missing CLIENT_ID in GoogleService-Info.plist).", false)
                    return
                }
                guard let presenter = Self.topViewController() else {
                    completion(nil, "Unable to present Google Sign-In.", false)
                    return
                }

                GIDSignIn.sharedInstance.configuration = GIDConfiguration(clientID: clientID)
                GIDSignIn.sharedInstance.signIn(withPresenting: presenter) { result, error in
                    if let error = error as NSError? {
                        let cancelled = error.domain == kGIDSignInErrorDomain &&
                            error.code == GIDSignInError.canceled.rawValue
                        completion(nil, error.localizedDescription, cancelled)
                        return
                    }
                    guard let user = result?.user,
                          let googleIdToken = user.idToken?.tokenString else {
                        completion(nil, "Failed to retrieve Google ID token.", false)
                        return
                    }
                    let credential = GoogleAuthProvider.credential(
                        withIDToken: googleIdToken,
                        accessToken: user.accessToken.tokenString
                    )
                    Auth.auth().signIn(with: credential) { authResult, authError in
                        if let authError = authError {
                            completion(nil, authError.localizedDescription, false)
                            return
                        }
                        authResult?.user.getIDTokenForcingRefresh(true) { firebaseToken, tokenError in
                            if let tokenError = tokenError {
                                completion(nil, tokenError.localizedDescription, false)
                                return
                            }
                            completion(firebaseToken, nil, false)
                        }
                    }
                }
            }
        }
        IosSocialAuthBridge.shared.signOut = {
            try? Auth.auth().signOut()
            GIDSignIn.sharedInstance.signOut()
        }
        #else
        IosSocialAuthBridge.shared.signInWithGoogle = nil
        IosSocialAuthBridge.shared.signOut = nil
        #endif
    }

    private func configurePhotoPickerBridge() {
        IosProfilePhotoPickerBridge.shared.pickPhoto = { [weak self] completion in
            DispatchQueue.main.async {
                guard let self = self,
                      let presenter = Self.topViewController() else {
                    _ = completion(nil)
                    return
                }
                self.pendingPhotoCallback?(nil)
                self.pendingPhotoCallback = { photo in
                    _ = completion(photo)
                }

                var config = PHPickerConfiguration()
                config.filter = .images
                config.selectionLimit = 1
                let picker = PHPickerViewController(configuration: config)
                picker.delegate = self
                presenter.present(picker, animated: true)
            }
        }
    }

    func picker(_ picker: PHPickerViewController, didFinishPicking results: [PHPickerResult]) {
        picker.dismiss(animated: true)
        guard let callback = pendingPhotoCallback else { return }
        pendingPhotoCallback = nil

        guard let itemProvider = results.first?.itemProvider,
              itemProvider.canLoadObject(ofClass: UIImage.self) else {
            callback(nil)
            return
        }

        itemProvider.loadObject(ofClass: UIImage.self) { object, _ in
            guard let image = object as? UIImage else {
                DispatchQueue.main.async { callback(nil) }
                return
            }
            let data = Self.compressImageUnderLimit(image: image, maxBytes: 5 * 1024 * 1024)
            guard let jpegData = data else {
                DispatchQueue.main.async { callback(nil) }
                return
            }
            let byteArray = Self.toKotlinByteArray(jpegData)
            let photo = PickedPhoto(bytes: byteArray, fileName: "avatar.jpg", mimeType: "image/jpeg")
            DispatchQueue.main.async { callback(photo) }
        }
    }

    private static func compressImageUnderLimit(image: UIImage, maxBytes: Int) -> Data? {
        let maxDimension: CGFloat = 1280
        let size = image.size
        let largest = max(size.width, size.height)
        let targetImage: UIImage
        if largest > maxDimension && largest > 0 {
            let scale = maxDimension / largest
            let newSize = CGSize(width: size.width * scale, height: size.height * scale)
            let renderer = UIGraphicsImageRenderer(size: newSize)
            targetImage = renderer.image { _ in
                image.draw(in: CGRect(origin: .zero, size: newSize))
            }
        } else {
            targetImage = image
        }

        var quality: CGFloat = 0.88
        while quality >= 0.4 {
            if let data = targetImage.jpegData(compressionQuality: quality),
               data.count <= maxBytes {
                return data
            }
            quality -= 0.1
        }
        return nil
    }

    private static func toKotlinByteArray(_ data: Data) -> KotlinByteArray {
        let byteArray = KotlinByteArray(size: Int32(data.count))
        data.withUnsafeBytes { rawBuffer in
            guard let base = rawBuffer.bindMemory(to: Int8.self).baseAddress else { return }
            for index in 0..<data.count {
                byteArray.set(index: Int32(index), value: base[index])
            }
        }
        return byteArray
    }

    private static func topViewController(
        base: UIViewController? = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow }?
            .rootViewController
    ) -> UIViewController? {
        if let nav = base as? UINavigationController {
            return topViewController(base: nav.visibleViewController)
        }
        if let tab = base as? UITabBarController {
            return topViewController(base: tab.selectedViewController)
        }
        if let presented = base?.presentedViewController {
            return topViewController(base: presented)
        }
        return base
    }

    func application(
        _ application: UIApplication,
        didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data
    ) {
        #if canImport(FirebaseMessaging)
        Messaging.messaging().apnsToken = deviceToken
        #endif
    }

    func application(
        _ application: UIApplication,
        didFailToRegisterForRemoteNotificationsWithError error: Swift.Error
    ) {
        print("APNs registration skipped/failed (expected without paid Apple Developer account): \(error.localizedDescription)")
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .badge, .sound])
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        let userInfo = response.notification.request.content.userInfo
        var payload: [String: String] = [:]
        for (key, value) in userInfo {
            if let keyString = key as? String {
                if let stringValue = value as? String {
                    payload[keyString] = stringValue
                } else if let numberValue = value as? NSNumber {
                    payload[keyString] = numberValue.stringValue
                }
            }
        }
        if !payload.isEmpty {
            IosPushNotificationBridge.shared.onNotificationTapped(data: payload)
        }
        completionHandler()
    }
}

#if canImport(FirebaseMessaging)
extension AppDelegate: MessagingDelegate {
    func messaging(_ messaging: Messaging, didReceiveRegistrationToken fcmToken: String?) {
        guard let token = fcmToken, !token.isEmpty else { return }
        IosPushNotificationBridge.shared.onNewToken(token: token)
    }
}
#endif

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate

    var body: some Scene {
        WindowGroup {
            ContentView()
                .onOpenURL { url in
                    #if canImport(GoogleSignIn)
                    GIDSignIn.sharedInstance.handle(url)
                    #endif
                }
        }
    }
}
