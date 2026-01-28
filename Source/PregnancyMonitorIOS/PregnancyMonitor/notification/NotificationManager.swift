//
//  NotificationManager.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 8/31/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import Foundation
import UserNotifications

class NotificationManager {
    static let CANCEL_ACTION: String = "CANCEL_ACTION"
    static let ALARM_CATEGORY: String = "alarm"
    
    // request permission
    func requestAlarmPermission() {
        let center = UNUserNotificationCenter.current()
        center.requestAuthorization(options: [.alert, .badge, .sound], completionHandler: {
            (granted, error) -> Void in
            if granted {
                print("thuan granted")
            } else {
                print("thuan not granted")
            }
        })
    }
    
    func scheduleAlarm(delegate: UNUserNotificationCenterDelegate, date: String, time: String) {
        // convert to date
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "dd.MM.yyyy HH:mm"
        dateFormatter.locale = Locale(identifier: "de_DE")
        if let dates = dateFormatter.date(from: date + " " + time) {
            var dateComponents = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute], from: dates)
            print("thuan before hour=\(dateComponents.hour!)")
            dateComponents.hour = dateComponents.hour! - 1
                 print("thuan after hour=\(dateComponents.hour!)")
            let trigger = UNCalendarNotificationTrigger(dateMatching: dateComponents, repeats: false)
            showAppointmentNotification(delegate:delegate, date: date, time: time, trigger: trigger, isNeedDelegate: true)
            
        } else {
            print("thuan can not schedule alarm time=\(time)")
        }
    }
    
    func showAppointmentNotification(delegate: UNUserNotificationCenterDelegate, date: String, time: String, trigger: UNNotificationTrigger, isNeedDelegate: Bool) {
        let center = UNUserNotificationCenter.current()
        if (isNeedDelegate) {
            center.delegate = delegate
        } else {
            center.delegate = nil
        }
        let content = UNMutableNotificationContent()
        content.title = NSLocalizedString("txt_attention", comment: "")
        content.body = String.init(format: NSLocalizedString("txt_remind_appointment", comment: ""), time)
        
        content.sound = UNNotificationSound(named: UNNotificationSoundName("emotional.mp3"))
        content.categoryIdentifier = NotificationManager.ALARM_CATEGORY
        //        if #available(iOS 12.0, *) {
        //            content.sound = .defaultCritical
        //        } else {
        //            // Fallback on earlier versions
        //            content.sound = .default
        //        }
        //print("thuan uuid=\(UUID().uuidString)")
        let request = UNNotificationRequest(identifier: date+time, content: content, trigger: trigger)
        center.add(request) {
            error in
            print("thuan error=\(error.debugDescription)")
        }
        // add action
        let cancelAction = UNNotificationAction(identifier: NotificationManager.CANCEL_ACTION, title: NSLocalizedString("btn_cancel", comment: ""), options: [])
        let category = UNNotificationCategory(identifier: NotificationManager.ALARM_CATEGORY,
                                              actions: [cancelAction],
                                              intentIdentifiers: [],
                                              options: [])
        center.setNotificationCategories([category])
    }
    
    // add category to local notification
    func addCategory() {
        // add action
        let cancelAction = UNNotificationAction(identifier: NotificationManager.CANCEL_ACTION, title: NSLocalizedString("btn_cancel", comment: ""), options: [])
        let category = UNNotificationCategory(identifier: NotificationManager.ALARM_CATEGORY,
                                              actions: [cancelAction],
                                              intentIdentifiers: [],
                                              options: [])
        //content.categoryIdentifier = "CATEGORY"
        UNUserNotificationCenter.current().setNotificationCategories([category])
        // Create the custom actions for the TIMER_EXPIRED category.
//        let snoozeAction = UNNotificationAction(identifier: "SNOOZE_ACTION",
//                                                title: "Snooze",
//                                                options: UNNotificationActionOptions(rawValue: 0))
//        let stopAction = UNNotificationAction(identifier: "STOP_ACTION",
//                                              title: "Stop",
//                                              options: .destructive)
//
//        let expiredCategory = UNNotificationCategory(identifier: "TIMER_EXPIRED",
//                                                     actions: [snoozeAction, stopAction],
//                                                     intentIdentifiers: [],
//                                                     options: UNNotificationCategoryOptions(rawValue: 0))
//        let center = UNUserNotificationCenter.current()
//        center.setNotificationCategories([expiredCategory])
    }
    
    func removeAlarm(withIdentifiers: String) {
        print("thuan removeAlarm withIdentifiers=\(withIdentifiers)")
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: [withIdentifiers])
    }
}
