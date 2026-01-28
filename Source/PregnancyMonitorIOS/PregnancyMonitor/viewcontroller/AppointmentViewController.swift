//
//  AppointmentViewController.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 7/27/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit
import UserNotifications
import AVFoundation
import AudioToolbox

class AppointmentViewController: BaseViewController, UITableViewDataSource, UITableViewDelegate, UNUserNotificationCenterDelegate, AVAudioPlayerDelegate {

    @IBOutlet weak var appointmentTableView: UITableView!
    @IBOutlet weak var appointmentTableViewHeight: NSLayoutConstraint!
    @IBOutlet weak var controlDatePickerTF: UITextField!
    @IBOutlet weak var controlTimePickerTF: UITextField!
    var cellHeight: CGFloat!
    
    @IBOutlet weak var addBtn: UIButton!
    var datePicker = UIDatePicker()
    var timePicker = UIDatePicker()
    var selectedDate: String! = ""
    var selectedTime: String! = ""
    
    var appointments: [Appointment] = []
    var databaseManager: DatabaseManager!
    var notificationManager: NotificationManager!
    var audioPlayer: AVAudioPlayer?
    
    override func viewDidLoad() {
        super.viewDidLoad()

        // Do any additional setup after loading the view.
        
        databaseManager = DatabaseManager()
        notificationManager = NotificationManager()
        
        // add full border
        appointmentTableView.layer.borderColor = UIColor.white.cgColor
        appointmentTableView.layer.borderWidth = 2
    
        // set color of tableview to transparent
        appointmentTableView.backgroundColor = UIColor.clear
        appointmentTableView.backgroundView = nil
        // set up date and time picker
        setUpDatePicker()
        setUpTimePicker()
        // get appointment from database
        if (selectedPregnancy != nil) {
            databaseManager.getAppointments(prenancy: selectedPregnancy!) {
                appointments in
                 print("3 current thread=\(Thread.current) size=\(appointments.count)")
                self.appointments = appointments
                //for a in self.appointments {
                //    print("1 app date=\(a.date!)")
                //}
                // add header item to appoitment list
                if let appDelete = UIApplication.shared.delegate as? AppDelegate {
                    print("add Header item")
                    let header: Appointment = Appointment(context: appDelete.persistentContainer.viewContext)
                    header.time = ""
                    header.date = ""
                    self.appointments.insert(header, at: 0)
                    self.appointmentTableView.reloadData()
                }
            }
        }
        
        notificationManager.requestAlarmPermission()
    }
    

    /*
    // MARK: - Navigation

    // In a storyboard-based application, you will often want to do a little preparation before navigation
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        // Get the new view controller using segue.destination.
        // Pass the selected object to the new view controller.
    }
    */
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        if cellHeight != cell.bounds.height {
            cellHeight = cell.bounds.height
            //print("thuan cellHeight=\(cellHeight ?? 0)")
        }
        // update tableview height
         if appointmentTableViewHeight.constant <  getHeightMaxOfTableView() {
            // inscrease height of table view
            //print("thuan inscrease height of table view")
             appointmentTableViewHeight.constant = tableView.contentSize.height
         } else {
             //print("thuan getHeightMaxOfTableView")
             appointmentTableViewHeight.constant = getHeightMaxOfTableView()
            let lastItemIndexPath = NSIndexPath(row: self.appointments.count-1, section: 0)
            self.appointmentTableView.scrollToRow(at: lastItemIndexPath as IndexPath, at: .bottom, animated: true)
        }
        // last item
        //if (indexPath.row == appointments.count - 1) {
        //    addBorderTableView()
        //}
    }
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        print("appointments.count=\(appointments.count)")
        return appointments.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cellIdentifier = "Appointment Cell"
        let cell = tableView.dequeueReusableCell(withIdentifier: cellIdentifier, for: indexPath) as! AppointmentTableViewCell
        
        if indexPath.row == 0 {
            // update header on top of list
            cell.numberLabel.font = UIFont.boldSystemFont(ofSize: 22)
            cell.dateLabel.font = UIFont.boldSystemFont(ofSize: 22)
            cell.timeLabel.font = UIFont.boldSystemFont(ofSize: 22)
            cell.numberLabel.text = "Nr."
            cell.dateLabel.text = "Tag"
            cell.timeLabel.text = "Uhr"
        } else {
            cell.numberLabel.font = UIFont.systemFont(ofSize: 18)
            cell.dateLabel.font = UIFont.systemFont(ofSize: 18)
            cell.timeLabel.font = UIFont.systemFont(ofSize: 18)
            let appointment: Appointment = appointments[indexPath.row]
            // update
            cell.numberLabel.text = String(indexPath.row)
            cell.dateLabel.text = appointment.date
            cell.timeLabel.text = appointment.time
            //print("row date=\(appointment.date), time=\(appointment.time)")
        }
        //print("row=\(indexPath.row)")
        return cell
    }
    
    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
        if indexPath.row == 0 {
            return false
        } else {
            return true
        }
    }
    
    func tableView(_ tableView: UITableView, titleForDeleteConfirmationButtonForRowAt indexPath: IndexPath) -> String? {
        return NSLocalizedString(NSLocalizedString("title_delete", comment: ""), comment: "")
    }
    
    func tableView(_ tableView: UITableView, commit editingStyle: UITableViewCell.EditingStyle, forRowAt indexPath: IndexPath) {
        if editingStyle == .delete {
            self.showDialog(title: NSLocalizedString("title_delete", comment: ""), message: NSLocalizedString("dialog_msg_delete_appointment", comment:""), handler: {
                action in
                if action.title! == NSLocalizedString("btn_delete", comment: "") {
                    // delete button is click
                    // remove alarm notification
                    self.notificationManager.removeAlarm(withIdentifiers: self.appointments[indexPath.row].date! + self.appointments[indexPath.row].time!)
                    // delete appointment in database
                    self.databaseManager.deleteAppointment(appointment: self.appointments[indexPath.row])
                    // delete in tableview
                    self.appointments.remove(at: indexPath.row)
                    // inscrease height of table to update actual height
                    self.appointmentTableViewHeight.constant -= self.cellHeight
                    tableView.beginUpdates()
                    tableView.deleteRows(at: [indexPath], with: .fade)
                    tableView.endUpdates()
                }
            })
        }
    }
    
    // add border top, left, right for table view
    //
//    func addBorderTableView() {
//        let topBborder = CALayer()
//        topBborder.backgroundColor = UIColor.white.cgColor
//        topBborder.frame = CGRect(x: 0, y: 0, width: appointmentTableView.frame.size.width, height: 2)
//        let leftBborder = CALayer()
//        leftBborder.backgroundColor = UIColor.white.cgColor
//        leftBborder.frame = CGRect(x: 0, y: 0, width: 2, height: appointmentTableView.frame.size.height)
//        let rightborder = CALayer()
//        rightborder.backgroundColor = UIColor.white.cgColor
//        rightborder.frame = CGRect(x: appointmentTableView.frame.size.width - 2, y: 0, width: 2, height: appointmentTableView.frame.size.height)
//        appointmentTableView.layer.addSublayer(topBborder)
//        appointmentTableView.layer.addSublayer(leftBborder)
//        appointmentTableView.layer.addSublayer(rightborder)
//    }
    
    func setUpDatePicker() {
        datePicker.datePickerMode = .date
        datePicker.preferredDatePickerStyle = .wheels
        let doneBtn = UIBarButtonItem(title: NSLocalizedString("btn_confirm", comment: ""), style: .plain, target: self, action: #selector(doneWithDatePicker))
          let cancelBtn = UIBarButtonItem(title: NSLocalizedString("btn_cancel", comment: ""), style: .plain, target: self, action: #selector(cancelDatePicker))
        let spaceBtn = UIBarButtonItem(barButtonSystemItem: UIBarButtonItem.SystemItem.flexibleSpace, target: nil, action: nil)
        let toolbar = UIToolbar()
        toolbar.sizeToFit()
        toolbar.setItems([cancelBtn, spaceBtn, doneBtn], animated: false)
        controlDatePickerTF.inputView = datePicker
        controlDatePickerTF.inputAccessoryView = toolbar
        controlDatePickerTF.isHidden = true
        
    }
    
    // when user click confirm button
    @objc func doneWithDatePicker() {
        // get date
        let formatter = DateFormatter()
        formatter.dateFormat = "dd.MM.yyyy"
        selectedDate = formatter.string(from: datePicker.date)
        print("selectedDate=\(selectedDate ?? "")")
        // check date
        // if selected date is in the past -> show dialog
        if Utils.getTimeStatus(seleteDate: selectedDate) == TimeStatus.PAST {
            selectedDate = ""
            // show error dialog
            showDialog(title:  NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_input_appointment_date_in_the_past",comment:"")) {
                action in
                //print("is clicked")
            }
            return
        }
        // end date picker
        //  self.view.endEditing(true)
        // show time picker
        controlTimePickerTF.becomeFirstResponder()
    }
    @objc func cancelDatePicker() {
        self.view.endEditing(true)
        // reset
        selectedDate = ""
        selectedTime = ""
    }
    
    func setUpTimePicker() {
        timePicker.datePickerMode = .time
        timePicker.preferredDatePickerStyle = .wheels
        // set to 24h
        //print("languageCode=\(NSLocale.current.languageCode!)_\(NSLocale.current.regionCode!)")
        timePicker.locale = Locale(identifier: "de_DE")
        let doneBtn = UIBarButtonItem(title: NSLocalizedString("btn_confirm", comment: ""), style: .plain, target: self, action: #selector(doneWithTimePicker))
        let cancelBtn = UIBarButtonItem(title: NSLocalizedString("btn_cancel", comment: ""), style: .plain, target: self, action: #selector(cancelTimePicker))
        let spaceBtn = UIBarButtonItem(barButtonSystemItem: UIBarButtonItem.SystemItem.flexibleSpace, target: nil, action: nil)
        let toolbar = UIToolbar()
        toolbar.sizeToFit()
        toolbar.setItems([cancelBtn, spaceBtn, doneBtn], animated: false)
        controlTimePickerTF.inputView = timePicker
        controlTimePickerTF.inputAccessoryView = toolbar
        controlTimePickerTF.isHidden = true
        
    }
    
    // when user click confirm button
    @objc func doneWithTimePicker() {
        // get time
        let formatter = DateFormatter()
        formatter.dateFormat = "HH:mm"
        selectedTime = formatter.string(from: timePicker.date)
        print("seletedTime=\(selectedTime ?? "")")
        // check time
        // check time is valid or not: 4 <= hour <= 22
        let hour = timePicker.calendar.component(.hour, from: timePicker.date)
        print("hour=\(hour)")
        if  hour < 4 || hour > 22 {
            selectedTime = ""
            showDialog(title:  NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_input_appointment_date_invalid",comment:"")) {
                action in
            }
            return
        }
        // check duplicate date and time
        if databaseManager.isExistAppointment(pregnancy: selectedPregnancy!, date: selectedDate, time: selectedTime) {
            selectedTime = ""
            showDialog(title:  NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_input_appointment_duplicate",comment:"")) {
                action in
            }
            return
        }
        // save to db
        let appointment: Appointment? = databaseManager.insertAppointment(date: selectedDate, time: selectedTime, pregnancy: selectedPregnancy!)
        // update tableview
        if appointment != nil {
            print("insert is successfull")
            // reload table
            appointments.append(appointment!)
            print("count=\(appointments.count)")
            var isScrollToLastItem: Bool = false
            if appointmentTableViewHeight.constant <  getHeightMaxOfTableView() {
                // increase height to a number to call table view to update actual height
                appointmentTableViewHeight.constant += cellHeight
            } else {
                isScrollToLastItem = true
            }
            let indexPath = IndexPath(row: appointments.count - 1, section: 0)
            appointmentTableView.beginUpdates()
            //print("indexPath=\(indexPath.row)")
            appointmentTableView.insertRows(at: [indexPath], with: .automatic)
            appointmentTableView.endUpdates()
            if isScrollToLastItem {
                // scroll to last item
                //let lastItemIndexPath = NSIndexPath(row: self.appointments.count-1, section: 0)
                //appointmentTableView.scrollToRow(at: lastItemIndexPath as IndexPath, at: .bottom, animated: true)
            }
           // schedule alarm
            notificationManager.scheduleAlarm(delegate: self, date: selectedDate, time: selectedTime)
        }
        // end time picker
        self.view.endEditing(true)
        // reset
        selectedDate = ""
        selectedTime = ""
    }
    @objc func cancelTimePicker() {
        self.view.endEditing(true)
        // reset
        selectedDate = ""
        selectedTime = ""
    }
    
    // call when click add appointment button
    @IBAction func onClickAddAppointment(_ sender: Any) {
        controlDatePickerTF.becomeFirstResponder()
    }
    
    // calculate height max of table view
    func getHeightMaxOfTableView() -> CGFloat {
        //print("thuan addBtn.frame.height=\(addBtn.frame.height), addBtn.bounds.height=\(addBtn.bounds.height)")
        let navigationBarHeight = navigationController?.navigationBar.frame.size.height ?? 0.0
        return self.view.frame.size.height - navigationBarHeight - (2*16) - addBtn.bounds.height
    }
    
    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification, withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        print("thuan userNotificationCenter willPresent")
        completionHandler([.list, .sound]) // list -> not tested yet
        //let trigger = UNTimeIntervalNotificationTrigger(timeInterval: 1, repeats: false)
        // time
        //let dateFormatter = DateFormatter()
        //dateFormatter.dateFormat = "HH:mm"
        //dateFormatter.locale = Locale(identifier: "de_DE")
        //let time = dateFormatter.string(from: notification.date)
        //showAppointmentNotification(time: time, trigger: trigger, isNeedDelegate: false)
    }
    
    func userNotificationCenter(_ center: UNUserNotificationCenter, openSettingsFor notification: UNNotification?) {
           print("thuan userNotificationCenter openSettingsFor")
    }
    
    func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse, withCompletionHandler completionHandler: @escaping () -> Void) {
        // is called when click on notification
       print("thuan userNotificationCenter didReceive")
        if response.actionIdentifier == NotificationManager.CANCEL_ACTION {
            print("thuan remove notification")
            UNUserNotificationCenter.current().removeAllDeliveredNotifications()
        }
    }

    
    // play appointment sound
//    func playSound() {
//        if let url = Bundle.main.url(forResource: "emotional", withExtension: "mp3") {
//            print("emotional.mp3 exists")
//            do {
//                let player = try AVAudioPlayer(contentsOf: url)
//                audioPlayer = player
//                audioPlayer?.prepareToPlay()
//                audioPlayer?.play()
//            } catch {
//                print("thuan error=\(error.localizedDescription)")
//            }
//        }
//    }
//
//    func stopSound() {
//        audioPlayer?.pause()
//        audioPlayer?.stop()
//        audioPlayer = nil
//    }
    
    
}
