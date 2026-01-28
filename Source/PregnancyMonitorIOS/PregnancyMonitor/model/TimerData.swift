//
//  TimerData.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 12.09.22.
//  Copyright © 2022 THFamily. All rights reserved.
//

import Foundation

/**
 * Model for timer dialog screen
 */
struct TimerData: Codable {
    var isOn: Bool
    var remainedMinutes: Int
    var selectedMinutes: Int
    var inputedValue: Int
}
