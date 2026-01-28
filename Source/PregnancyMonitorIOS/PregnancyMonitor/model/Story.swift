//
//  Story.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 8/31/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import Foundation
class Story {
    var title: String = ""
    var content: String = ""
    var quote: String = ""
    init(title: String, content: String, quote: String) {
        self.title = title
        self.content = content
        self.quote = quote
    }
}
