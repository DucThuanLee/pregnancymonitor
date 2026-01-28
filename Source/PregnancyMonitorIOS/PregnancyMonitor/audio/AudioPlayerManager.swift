//
//  AudioPlayerManager.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 9/3/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import Foundation
import AVFoundation
import MediaPlayer

class AudioPlayerManager {
    static let shared = AudioPlayerManager()
    var audioPlayerDelegate: AVAudioPlayerDelegate?
    var songPlayer: AVAudioPlayer?
    var songs: [Song] = [Song]()
    var currentPos: Int = 0
    var currentRepeatMode: RepeatMode = RepeatMode.REPEAT_ALL
    var countDownTimer: Timer!

    init() {
        print("thuan init AudioPlayerManager")
        setupRemoteTransportControls()
    }
    func updateSongs(songs: [Song]) {
        self.songs = songs
    }
    
    func prepareSongAndSession(pos: Int) -> Bool {
        if songs.count == 0 || pos >= songs.count {
            print("thuan prepareSongAndSession songs.count == 0 || currentPos >= songs.count")
            return false
        }
        if songPlayer != nil {
            print("thuan stop before start new ")
            songPlayer?.stop()
        }
        currentPos = pos
        return prepareSongAndSession()
    }
    
    private func prepareSongAndSession() -> Bool {
        // TODO need refactoring read from file
        //print("thuan before prepareSongAndSession pos=\(pos), fileName=\(songs[currentPos].fileName)")
        let fileName = songs[currentPos].fileName.replacingOccurrences(of: ".mp3", with: "")
        if let url = Bundle.main.url(forResource: fileName, withExtension: "mp3", subdirectory: "assets/music") {
            //print("thuan prepareSongAndSession pos=\(pos), url=\(url.absoluteString)")
            do {
                let data = try Data(contentsOf: url)
                songPlayer = try AVAudioPlayer(data: data)
                songPlayer?.delegate = audioPlayerDelegate
                songPlayer?.prepareToPlay()
                // create audio session
                let audioSession = AVAudioSession.sharedInstance()
                try audioSession.setCategory(.playback)
                try audioSession.setActive(true, options: .init())
                // play
                let result = songPlayer?.play() ?? false
                setupNowPlaying()
                //setupRemoteTransportControls()
                return result
            } catch {
                print("thuan prepareSongAndSession error=\(error.localizedDescription)")
                
            }
        }
        return false
    }
    
    func playPause() {
        if !(songPlayer?.isPlaying ?? false){
            songPlayer?.play()
        } else {
            songPlayer?.pause()
        }
    }
    
    func pause() {
        if (songPlayer?.isPlaying ?? false) {
            songPlayer?.pause()
        }
    }
    
    // two mode: auto (auto next when finished) and manual (user click)
    func next(isManual: Bool) {
        if isManual {
            let result1 = prepareSongAndSession(pos: calculateCurrentPos(isNext: true))
            print("thuan next() isManual result1=\(result1)")
        } else {
            switch currentRepeatMode {
            case RepeatMode.REPEAT_ALL:
                let result1 = prepareSongAndSession(pos: calculateCurrentPos(isNext: true))
                print("thuan next() result1=\(result1)")
            case RepeatMode.REPEAT_ONE:
                // play with current song
                let result2 = prepareSongAndSession()
                print("thuan next() result1=\(result2)")
            default:
                // no repeat
                break
            }
        }
    }
    
    func prev() {
        // only one mode: manual
        if (songs.count == 0) {
            print("thuan prev() songs.count == 0")
            return
        }
        let resultPrev = prepareSongAndSession(pos: calculateCurrentPos(isNext: false))
        print("thuan prev() resultPrev=\(resultPrev)")
    }
    
    func isPlaying() -> Bool {
        return songPlayer?.isPlaying ?? false
    }
    
    func setRepeatMode() {
        switch currentRepeatMode {
        case RepeatMode.REPEAT_ALL:
            // all -> one
            currentRepeatMode = RepeatMode.REPEAT_ONE
        case RepeatMode.REPEAT_ONE:
            // one -> none
            currentRepeatMode = RepeatMode.REPEAT_NONE
        default:
            // none -> all
            currentRepeatMode = RepeatMode.REPEAT_ALL
        }
    }
    
    /**
     * Calcuate position when there is a request to play next song
     * @return
     */
    func calculateCurrentPos(isNext: Bool) -> Int {
        var cPos: Int = currentPos
        if cPos > 0 && cPos < songs.count - 1 {
            if (isNext) {
                cPos += 1
            } else {
                // prev
                cPos -= 1
            }
        } else if (currentPos == 0) {
            if (isNext) {
                cPos += 1
            } else {
                cPos = songs.count - 1;
            }
        } else if cPos == (songs.count - 1) {
            if (isNext) {
                cPos = 0
            } else {
                cPos = songs.count - 2
            }
        } else {
            // do nothing
        }
        return cPos;
    }
    
    func setupRemoteTransportControls() {
          print("thuan setupRemoteTransportControls")
        // Get the shared MPRemoteCommandCenter
        let commandCenter = MPRemoteCommandCenter.shared()
        
        commandCenter.playCommand.addTarget { [unowned self] event in
            self.playPause()
            print("thuan playCommand")
            return .success
        }
        
        // Add handler for Pause Command
        commandCenter.pauseCommand.addTarget { [unowned self] event in
            self.playPause()
            print("thuan pauseCommand")
            return .success
        }
        
        commandCenter.nextTrackCommand.addTarget(handler: {
            [unowned self] event in
            print("thuan nextTrackCommand")
            self.next(isManual: true)
            return .success
        })
        
        commandCenter.previousTrackCommand.addTarget(handler: {
            [unowned self] event in
            self.prev()
            return .success
        })
        
        commandCenter.changePlaybackPositionCommand.addTarget(handler: {
            [unowned self] event in
            if event is MPChangePlaybackPositionCommandEvent {
                let currentPosition = (event as! MPChangePlaybackPositionCommandEvent).positionTime
                self.songPlayer?.currentTime = currentPosition
                self.updateNowPlayingInfor(currentPosition: currentPosition)
            }
            return .commandFailed
        })
    }
    
    func setupNowPlaying() {
        print("thuan setupNowPlaying")
        var nowPlayingInfo = [String : Any]()
        nowPlayingInfo[MPMediaItemPropertyTitle] = songs[currentPos].title
        nowPlayingInfo[MPMediaItemPropertyArtist] = songs[currentPos].artist
        if let image = UIImage(named: "ic_song") {
            nowPlayingInfo[MPMediaItemPropertyArtwork] = MPMediaItemArtwork(boundsSize: image.size, requestHandler: {
                size in
                return image
            })
        }
        nowPlayingInfo[MPNowPlayingInfoPropertyElapsedPlaybackTime] = songPlayer?.currentTime
        nowPlayingInfo[MPMediaItemPropertyPlaybackDuration] = songPlayer?.duration
        nowPlayingInfo[MPNowPlayingInfoPropertyPlaybackRate] = 1
        // Set the metadata
        MPNowPlayingInfoCenter.default().nowPlayingInfo = nowPlayingInfo
    }
    
    // when changing playback position
    func updateNowPlayingInfor(currentPosition: Double) {
        // update now playing information
        var currentNowPlayingInfor = MPNowPlayingInfoCenter.default().nowPlayingInfo
        currentNowPlayingInfor?[MPNowPlayingInfoPropertyElapsedPlaybackTime] = currentPosition
        MPNowPlayingInfoCenter.default().nowPlayingInfo = currentNowPlayingInfor
    }
    
    func startCountDownTimer(callback: @escaping() -> Void) {
        stopCountDownTimer()
        //print("thuan start count down timer")
        countDownTimer = Timer.scheduledTimer(withTimeInterval: 60, repeats: true, block: {_ in
            print("thuan executed")
            // callback here
            callback()
        })
    }
    
    func stopCountDownTimer() {
        if (countDownTimer != nil) {
            countDownTimer.invalidate()
            countDownTimer = nil
        }
    }
    
}

