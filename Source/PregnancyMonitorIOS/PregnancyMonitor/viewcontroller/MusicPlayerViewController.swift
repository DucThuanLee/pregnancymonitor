//
//  MusicPlayerViewController.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 7/27/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit
import AVFoundation

class MusicPlayerViewController: BaseViewController, UITableViewDelegate, UITableViewDataSource, AVAudioPlayerDelegate,
                                 TimerDialogDelegate {
    

    @IBOutlet weak var musicControlAreaView: UIView!
    @IBOutlet weak var repeatModeBtn: UIBarButtonItem!
    @IBOutlet weak var nextBtn: UIBarButtonItem!
    @IBOutlet weak var playPauseBtn: UIBarButtonItem!
    @IBOutlet weak var prevBtn: UIBarButtonItem!
    @IBOutlet weak var timeBtn: UIBarButtonItem!
    @IBOutlet weak var slider: UISlider!
    @IBOutlet weak var songTableView: UITableView!
    @IBOutlet weak var startTimeLabel: UILabel!
    @IBOutlet weak var endTimeLabel: UILabel!
    var timer: Timer?
    
    var songs: [Song] = [Song]()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        
        AudioPlayerManager.shared.audioPlayerDelegate = self
        songTableView.delegate = self
        songTableView.dataSource = self
        musicControlAreaView.isHidden = true
        //songTableView.rowHeight = UITableView.automaticDimension
        //songTableView.estimatedRowHeight = 60
        initMusicPlayer()
        updateTimerBtn()
        // update ui
        if AudioPlayerManager.shared.songPlayer != nil {
            musicControlAreaView.isHidden = false
            updatePlayPauseBtn()
            updateRepeatModeBtn()
            updateSlider()
            songTableView.selectRow(at: IndexPath(row: AudioPlayerManager.shared.currentPos, section: 0), animated: true, scrollPosition: .none)
        }
    }
    
    override func viewDidAppear(_ animated: Bool) {
        print("thuan viewDidAppear")
        self.becomeFirstResponder()
        //UIApplication.shared.beginReceivingRemoteControlEvents()
    }
    override func viewWillDisappear(_ animated: Bool) {
        print("thuan viewWillDisappear")
        stopSchedule()
    }

    /*
    // MARK: - Navigation

    // In a storyboard-based application, you will often want to do a little preparation before navigation
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        // Get the new view controller using segue.destination.
        // Pass the selected object to the new view controller.
    }
    */
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return songs.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cellIdentifier = "Song Cell"
        let cell = tableView.dequeueReusableCell(withIdentifier: cellIdentifier, for: indexPath) as! SongTableViewCell
        cell.title.text = songs[indexPath.row].title
        cell.artist.text = songs[indexPath.row].artist
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        // update ui here
        musicControlAreaView.isHidden = false
        let result = AudioPlayerManager.shared.prepareSongAndSession(pos: indexPath.row)
        print("thuan result play=\(result)")
        initSlider()
        updatePlayPauseBtn()
    }
    
    func audioPlayerDidFinishPlaying(_ player: AVAudioPlayer, successfully flag: Bool) {
        print("audioPlayerDidFinishPlaying successfully=\(flag)")
        // auto next song
        nextSong(isManual: false)
        initSlider()
        updatePlayPauseBtn()
    }
    
    func audioPlayerDecodeErrorDidOccur(_ player: AVAudioPlayer, error: Error?) {
        print("thuan audioPlayerDecodeErrorDidOccur error=\(error?.localizedDescription ?? "")")
    }

    @IBAction func onClickSlider(_ sender: Any) {
        //print("thuan slider current
        AudioPlayerManager.shared.songPlayer?.currentTime = TimeInterval(slider.value)
        AudioPlayerManager.shared.updateNowPlayingInfor(currentPosition: Double(slider.value))
        startTimeLabel.text = Utils.convertToTime(seconds: Double(slider.value))
    }
    
    func initMusicPlayer() {
        if let url = Bundle.main.url(forResource: "music", withExtension: "json", subdirectory: "assets/music") {
            print("thuan music.json exists url=\(url)")
            do {
                let data = try Data(contentsOf: url)
                let jsonData = try JSONSerialization.jsonObject(with: data, options: .allowFragments)
                if let array = jsonData as? [String] {
                    print("thuan array=\(array.count)")
                }
                if let dic = jsonData as? [[String:String]] {
                   print("thuan dic=\(dic.count)")
                    for (_, value) in dic.enumerated() {
                    songs.append(Song(title: value["title"] ?? "", artist: value["artist"] ?? "", fileName: value["file_name"] ?? "", duration: value["duration"] ?? ""))
                    }
                    AudioPlayerManager.shared.updateSongs(songs: songs)
                }
            } catch {
                print("error=\(error.localizedDescription)")
            }
        }
    }
    
    @IBAction func onClickTimer(_ sender: Any) {
        // show timer dialog
        let storyboard = UIStoryboard(name: "TimerDialog",bundle: .main)
        let vc = storyboard.instantiateViewController(withIdentifier: "TimerDialogVC") as! TimerDialogViewController
        vc.delegate = self
        present(vc, animated: true)
    }
    
    @IBAction func onClickPrev(_ sender: Any) {
        prevSong()
    }
    
    @IBAction func onClickPlayPause(_ sender: Any) {
        AudioPlayerManager.shared.playPause()
        updatePlayPauseBtn()
    }
    
    @IBAction func onClickNext(_ sender: Any) {
        nextSong(isManual: true)
    }
    
    @IBAction func onClickRepeaMode(_ sender: Any) {
        AudioPlayerManager.shared.setRepeatMode()
        updateRepeatModeBtn()
    }
    
    func updatePlayPauseBtn() {
        var image = UIImage(named: "pause_white_48pt")
        //print("thuan updatePlayPauseBtn isPlaying=\(audioPlayerManager.isPlaying())")
        if !AudioPlayerManager.shared.isPlaying() {
            // pause
            image = UIImage(named: "play_arrow_white_48pt")
            stopSchedule()
        } else {
            // play
            startSchedule()
        }
        playPauseBtn.image = image
    }
    
    func updateRepeatModeBtn() {
        var image = UIImage(named: "repeat_all_white_24pt")
        switch AudioPlayerManager.shared.currentRepeatMode {
        case RepeatMode.REPEAT_ALL:
            repeatModeBtn.tintColor = UIColor.blue
        case RepeatMode.REPEAT_ONE:
            image = UIImage(named: "repeat_one_white_24pt")
            repeatModeBtn.tintColor = UIColor.blue
        default:
            // none
            repeatModeBtn.tintColor = UIColor.white
            
        }
        repeatModeBtn.image = image
    }
    
    // next song: both manual and auto
    func nextSong(isManual: Bool) {
        AudioPlayerManager.shared.next(isManual: isManual)
        songTableView.selectRow(at: IndexPath(row: AudioPlayerManager.shared.currentPos, section: 0), animated: true, scrollPosition: .none)
        initSlider()
        updatePlayPauseBtn()
    }
    
    func prevSong() {
        AudioPlayerManager.shared.prev()
        songTableView.selectRow(at: IndexPath(row: AudioPlayerManager.shared.currentPos, section: 0), animated: true, scrollPosition: .none)
        initSlider()
        updatePlayPauseBtn()
    }
    
    // init when click on song or auto next song
    func initSlider() {
        startTimeLabel.text = "00:00"
        endTimeLabel.text = AudioPlayerManager.shared.songs[AudioPlayerManager.shared.currentPos].duration
        slider.value = 0
        slider.minimumValue = 0
        if let duration = AudioPlayerManager.shared.songPlayer?.duration {
            slider.maximumValue = Float(duration)
            //print("thuan duration=\(duration), max=\(slider.maximumValue)")
        }
    }
    
    func updateSlider() {
        let currentValue: Double = AudioPlayerManager.shared.songPlayer?.currentTime ?? 0
        startTimeLabel.text = Utils.convertToTime(seconds: currentValue)
        endTimeLabel.text = AudioPlayerManager.shared.songs[AudioPlayerManager.shared.currentPos].duration
        slider.minimumValue = 0
        slider.maximumValue = Float(AudioPlayerManager.shared.songPlayer?.duration ?? 0)
        slider.value = Float(currentValue)
        //print("thuan duration=\(duration), max=\(slider.maximumValue)")
    }
    
    // update progress is current song value
    @objc func updateProgress() {
        //print("thuan updateProgress")
        let currentValue: Double = AudioPlayerManager.shared.songPlayer?.currentTime ?? 0
        slider.value = Float(currentValue)
        startTimeLabel.text = Utils.convertToTime(seconds: currentValue)
    }
    
    func startSchedule() {
        print("thuan startSchedule")
        timer = Timer.scheduledTimer(timeInterval: 1, target: self, selector: #selector(updateProgress), userInfo: nil, repeats: true)
    }
    
    func stopSchedule() {
        print("thuan stopSchedule")
        timer?.invalidate()
    }
    
    // call when go back from background
    func checkToStartSchedule() {
        if AudioPlayerManager.shared.isPlaying() {
            startSchedule()
        }
    }
    
    override var canBecomeFirstResponder: Bool {
        get {
            return true
        }
    }
    
    func updateUIReturningFromBackground() {
        // update playback area
        var image = UIImage(named: "pause_white_48pt")
        //print("thuan updatePlayPauseBtn isPlaying=\(audioPlayerManager.isPlaying())")
        if (AudioPlayerManager.shared.songPlayer == nil) {
            print("thuan updateUIReturningFromBackground songPlayer = nil")
            return
        }
        if !AudioPlayerManager.shared.isPlaying() {
            // pause
            image = UIImage(named: "play_arrow_white_48pt")
        }
        playPauseBtn.image = image
        let duration = AudioPlayerManager.shared.songs[AudioPlayerManager.shared.currentPos].duration
        if (endTimeLabel.text != duration) {
            endTimeLabel.text = duration
            print("thuan updateUIReturningFromBackground endTimeLabel")
        }
        let maximumValue = Float(AudioPlayerManager.shared.songPlayer?.duration ?? 0)
        if (slider.maximumValue != maximumValue) {
            print("thuan updateUIReturningFromBackground maximumValue")
            slider.maximumValue = maximumValue
        }
        let currentValue = Float(AudioPlayerManager.shared.songPlayer?.currentTime ?? 0)
        if (slider.value != Float(currentValue)) {
            print("thuan updateUIReturningFromBackground slider.value != currentValue")
            slider.value = currentValue
            startTimeLabel.text = Utils.convertToTime(seconds: Double(currentValue))
        }
        // update tableview
        let currentPositionTableView = songTableView.indexPathForSelectedRow?.row
        let currentPositionPlayers = AudioPlayerManager.shared.currentPos
        if (currentPositionTableView != currentPositionPlayers) {
            print("thuan updateUIReturningFromBackground row of tableview")
            songTableView.selectRow(at: IndexPath(row: AudioPlayerManager.shared.currentPos, section: 0), animated: true, scrollPosition: .none)
        }
    }
    
    private func updateTimerBtn() {
        if let timerData = Utils.getTimerData() {
            if (timerData.isOn) {
                timeBtn.image = UIImage(named: "timer_on_white_24pt")
            } else {
                timeBtn.image = UIImage(named: "timer_off_white_24pt")
            }
        }
    }
    
    // called when user click "Cancel" on timer dialog
    func cancel() {
        print("thuan cancel")
        // do nothing
        //AudioPlayerManager.shared.stopCountDownTimer()
    }
    
    // called when user click "Confirm" on timer dialog
    func confirm() {
        //print("thuan confirm")
        if let data = Utils.getTimerData(), data.isOn != true ||  data.remainedMinutes == 0 {
            print("thuan confirm() does not start count down timer")
            return
        }
        updateTimerBtn()
        // start count down
        AudioPlayerManager.shared.startCountDownTimer(callback: {
            // count down
            if var data = Utils.getTimerData() {
                data.remainedMinutes = data.remainedMinutes - 1
                if data.remainedMinutes <= 0 {
                    data = TimerData(isOn: false, remainedMinutes: 0, selectedMinutes: 0, inputedValue: 0)
                    // cancel count down
                    AudioPlayerManager.shared.stopCountDownTimer()
                    // stop music
                    AudioPlayerManager.shared.pause()
                    self.updatePlayPauseBtn()
                    self.timeBtn.image = UIImage(named: "timer_off_white_24pt")
                }
                Utils.saveTimerData(timeData: data)
                print("thuan count down timerdata=\(data)")
                // update timer dialog if timer dialog is displaying
                if let visibleViewController = (UIApplication.shared.delegate as! AppDelegate).getVisibleViewController(), visibleViewController is TimerDialogViewController {
                    print("thuan update UI for timer dialog")
                    (visibleViewController as! TimerDialogViewController).updateUI()
                }
            }
         })
    }
}
