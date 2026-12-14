import SwiftUI
import UIKit
import UserNotifications
import Shared
#if canImport(FirebaseCore)
import FirebaseCore
#endif
#if canImport(FirebaseMessaging)
import FirebaseMessaging
#endif

final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil
    ) -> Bool {
        #if canImport(FirebaseCore)
        FirebaseApp.configure()
        #endif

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
        }
    }
}
