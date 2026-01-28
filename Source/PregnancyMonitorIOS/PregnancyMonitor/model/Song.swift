//
//  Song.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 9/3/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import Foundation

class Song {
    var title: String
    var artist: String
    var fileName: String
    var duration: String
    
    init(title: String, artist: String, fileName: String, duration: String) {
        self.title = title
        self.artist = artist
        self.fileName = fileName
        self.duration = duration
    }
}
