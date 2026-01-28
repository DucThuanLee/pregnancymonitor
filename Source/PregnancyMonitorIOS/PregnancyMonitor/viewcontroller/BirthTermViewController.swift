//
//  BirthTermViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/22/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class BirthTermViewController: BaseViewController {
    
    @IBOutlet weak var displayLastPeriodStackView: UIStackView!
    @IBOutlet weak var displayExtraInfoStackView: UIStackView!
    @IBOutlet weak var expandLastPeriodStackView: UIStackView!
    @IBOutlet weak var expandExtraInfoStackView: UIStackView!
    @IBOutlet weak var expandExtraInfoIv: UIImageView!
    @IBOutlet weak var expandLastPeriodIv: UIImageView!
    @IBOutlet weak var birthTermDateIv: UIImageView!
    @IBOutlet weak var lastPeriodDateIv: UIImageView!
    @IBOutlet weak var birthTermDateLabel: UILabel!
    @IBOutlet weak var lastPeriodDateLabel: UILabel!
    // use to show and hide datepicker
    @IBOutlet weak var controlDatePickerTextField: UITextField!
    // assign when date icon is selected
    @IBOutlet weak var selectedDateIv: UIImageView?
    // extra information
    
    @IBOutlet weak var birthTermPredictRangeValue: UILabel!
    @IBOutlet weak var trimesterValue: UILabel!
    @IBOutlet weak var monthOfPregnancyValue: UILabel!
    @IBOutlet weak var pregnancyTimeValue: UILabel!
    @IBOutlet weak var weekOfPregnancyValue: UILabel!
    @IBOutlet weak var numberOfdayToPregnancyValue: UILabel!
    // extra information
    var currentBirthTerm: BirthTerm?
    var databaseManager: DatabaseManager!
    
    var datePicker = UIDatePicker()
    
    var expandMoreImage: UIImage? {
        get {
            return UIImage(named: "ic_expand_more_black") ?? nil
        }
    }
    
    var expandLessImage: UIImage? {
        get{
            return UIImage(named: "ic_expand_less_black") ?? nil
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // init object
        databaseManager = DatabaseManager()
        // Do any additional setup after loading the view.
        displayLastPeriodStackView.isHidden = true
        displayExtraInfoStackView.isHidden = true
        expandLastPeriodStackView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapExpandLastPeriodStackView(sender:))))
        expandExtraInfoStackView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapExpandExtraInfoStackView(sender:))))
        birthTermDateIv.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapBirthTermDateIv(sender:))))
        lastPeriodDateIv.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapLastPeriodDateIv(sender:))))
        // set up date picker
        setUpDatePicker()
        selectedDateIv = nil
        // get birth term from database
        if selectedPregnancy != nil {
            let birthTermList: [BirthTerm] = databaseManager.getBirthTerm(prenancy: selectedPregnancy!)
            if birthTermList.count > 0 {
                print("Have birth term")
                currentBirthTerm = birthTermList[0]
                birthTermDateLabel.text = currentBirthTerm?.birthTerm
                lastPeriodDateLabel.text = currentBirthTerm?.lastPeriod
                // update extra information
                let extraInfo: BirthTermExtraInformation? = Utils.getBirthTermExtraInformation(birthTerm: currentBirthTerm!)
                updateExtraInformation(extraInfo: extraInfo)
            } else {
                let currentDate: String = Utils.getCurrentDate()
                print("current date=\(currentDate)")
                birthTermDateLabel.text = currentDate
                lastPeriodDateLabel.text = currentDate
            }
        }
    }

    /*
    // MARK: - Navigation

    // In a storyboard-based application, you will often want to do a little preparation before navigation
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        // Get the new view controller using segue.destination.
        // Pass the selected object to the new view controller.
    }
    */

    @objc func tapExpandLastPeriodStackView(sender : UITapGestureRecognizer) {
        //print("tapExpandLastPeriodStackView state=\(sender.self.state)")
        if expandLastPeriodIv.image == expandMoreImage {
            expandLastPeriodIv.image = expandLessImage
            displayLastPeriodStackView.isHidden = false
        } else {
            expandLastPeriodIv.image = expandMoreImage
            displayLastPeriodStackView.isHidden = true
        }
    }
    
    @objc func tapExpandExtraInfoStackView(sender : UITapGestureRecognizer) {
        //print("tapExpandExtraInfoStackView state=\(sender.self.state)")
        if expandExtraInfoIv.image == expandMoreImage {
            expandExtraInfoIv.image = expandLessImage
            if currentBirthTerm == nil {
                  displayExtraInfoStackView.isHidden = true
                // show error dialog
                showDialog(title: NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_no_birth_term", comment: ""), handler: {
                    action in
                    print("button on dialog is clicked")
                })
            } else {
                displayExtraInfoStackView.isHidden = false
            }
        } else {
            expandExtraInfoIv.image = expandMoreImage
            displayExtraInfoStackView.isHidden = true
        }
    }
    
    @objc func tapBirthTermDateIv(sender : UITapGestureRecognizer) {
        print("tapBirthTermDateIv")
        selectedDateIv = birthTermDateIv
        controlDatePickerTextField.becomeFirstResponder()
    }
    
    @objc func tapLastPeriodDateIv(sender : UITapGestureRecognizer) {
        print("tapLastPeriodDateIv")
        selectedDateIv = lastPeriodDateIv
        controlDatePickerTextField.becomeFirstResponder()
    }
    
    @objc func doneDatePicker() {
        let formatter = DateFormatter()
        formatter.dateFormat = "dd.MM.yyyy"
        let selectedDate = formatter.string(from: datePicker.date)
        self.view.endEditing(true)
        print("selected time=\(selectedDate)")
        var isInsert: Bool = false
        if currentBirthTerm == nil {
            print("update isSave=true")
            isInsert = true
        }
        let status: TimeStatus? = Utils.getTimeStatus(seleteDate: selectedDate)
        if selectedDateIv == birthTermDateIv {
            print("is birthTermDateIv")
            birthTermDateLabel.text = selectedDate
            if status == TimeStatus.PAST {
                showDialog(title:  NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_input_birth_term",comment:"")) {
                    action in
                }
                return
            }
            // get last period
            let lastPeriodFromBirthTerm: String? = Utils.calculateLastPeriodFromBirthTerm(seleteDate: selectedDate)
            if lastPeriodFromBirthTerm != nil {
                let lastPeriodDate: [Int]? = Utils.getDateIntArrFromDateString(date: lastPeriodFromBirthTerm!)
                if lastPeriodDate != nil && lastPeriodDate?.count == 3 {
                    let dayOfMonthL: Int = lastPeriodDate![0]
                    let monthL: Int = lastPeriodDate![1]
                    let yearL: Int = lastPeriodDate![2]
                    let status: TimeStatus? = Utils.getTimeStatus(year: yearL, month: monthL, day: dayOfMonthL)
                    if  status == TimeStatus.FUTURE {
                        showDialog(title:  NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_input_birth_term_far_in_the_future",comment:"")) {
                            action in
                        }
                        return
                    }
                    // update last period label
                    lastPeriodDateLabel.text = lastPeriodFromBirthTerm
                    if isInsert {
                        print("insert birth term")
                        currentBirthTerm = databaseManager.insertBirthTerm(birthTermDate: selectedDate, lastPeriodDate: lastPeriodFromBirthTerm!, pregnancy: selectedPregnancy!)
                    } else if let cBirthTerm = currentBirthTerm?.birthTerm, cBirthTerm != selectedDate {
                        print("update birth term")
                        currentBirthTerm?.birthTerm = selectedDate
                        currentBirthTerm?.lastPeriod = lastPeriodFromBirthTerm!
                        // update
                        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
                            appDelegate.saveContext()
                        }
                    }
                }
            }
        } else if selectedDateIv == lastPeriodDateIv {
            print("is lastPeriodDateIv")
            lastPeriodDateLabel.text = selectedDate
            if status == TimeStatus.FUTURE {
                showDialog(title:  NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_input_last_period",comment:"")) {
                    action in
                }
                return
            }
            // get birth term from last period
            let birthTermFromLastPeriod: String? = Utils.calculateBirthTermFromLastPeriod(seleteDate: selectedDate)
            if birthTermFromLastPeriod != nil {
                let birthTermDate: [Int]? = Utils.getDateIntArrFromDateString(date: birthTermFromLastPeriod!)
                if birthTermDate != nil && birthTermDate?.count == 3 {
                    let dayOfMonthL: Int = birthTermDate![0]
                    let monthL: Int = birthTermDate![1]
                    let yearL: Int = birthTermDate![2]
                    let status: TimeStatus? = Utils.getTimeStatus(year: yearL, month: monthL, day: dayOfMonthL)
                    if  status == TimeStatus.PAST {
                        showDialog(title:  NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_input_birth_term",comment:"")) {
                            action in
                        }
                        return
                    }
                    // update birth term label
                    birthTermDateLabel.text = birthTermFromLastPeriod
                    // insert or update
                    if isInsert {
                        print("insert birth term")
                        currentBirthTerm = databaseManager.insertBirthTerm(birthTermDate: birthTermFromLastPeriod!, lastPeriodDate: selectedDate, pregnancy: selectedPregnancy!)
                    } else if let cLastPeriod = currentBirthTerm?.lastPeriod, cLastPeriod != selectedDate {
                        print("update birth term")
                        currentBirthTerm?.birthTerm = birthTermFromLastPeriod
                        currentBirthTerm?.lastPeriod = selectedDate
                        // update
                        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
                            appDelegate.saveContext()
                        }
                    }
                }
            }
        }
        if selectedDateIv != nil && currentBirthTerm != nil {
            // update extra information
            let extraInfo: BirthTermExtraInformation? = Utils.getBirthTermExtraInformation(birthTerm: currentBirthTerm!)
            updateExtraInformation(extraInfo: extraInfo)
        }
        // reset
        selectedDateIv = nil
    }
    
    @objc func cancelDatePicker() {
        self.view.endEditing(true)
        // reset
        selectedDateIv = nil
    }
    
    func setUpDatePicker() {
        print("setUpDatePicker")
        datePicker.datePickerMode = .date
        datePicker.preferredDatePickerStyle = .wheels
        
        let toolbar = UIToolbar()
        toolbar.sizeToFit()
        let doneBtn = UIBarButtonItem(title: NSLocalizedString("btn_confirm", comment: ""), style: .plain, target: self, action: #selector(doneDatePicker))
        let cancelBtn = UIBarButtonItem(title: NSLocalizedString("btn_cancel", comment: ""), style: .plain, target: self, action: #selector(cancelDatePicker))
        let spaceBtn = UIBarButtonItem(barButtonSystemItem: UIBarButtonItem.SystemItem.flexibleSpace, target: nil, action: nil)
        toolbar.setItems([cancelBtn, spaceBtn, doneBtn], animated: false)
        controlDatePickerTextField.inputView = datePicker
        controlDatePickerTextField.inputAccessoryView = toolbar
        controlDatePickerTextField.isHidden = true
    }
    
    func updateExtraInformation(extraInfo: BirthTermExtraInformation?) {
        if (extraInfo == nil) {
            print("updateExtraInformation extraInfo == nil")
            return;
        }
        birthTermPredictRangeValue.text = extraInfo!.birthTermRangePredict
        trimesterValue.text = String(format: NSLocalizedString("txt_extra_info_trimester_value", comment: ""), extraInfo!.trimester)
        monthOfPregnancyValue.text = String(format: NSLocalizedString("txt_extra_info_month_value", comment: ""), extraInfo!.monthOfPregnancy)
        weekOfPregnancyValue.text = String(format: NSLocalizedString("txt_extra_info_week_value", comment: ""), extraInfo!.weekOfPregnancy)
        pregnancyTimeValue.text = extraInfo!.pregnancyTime
        numberOfdayToPregnancyValue.text = String(format: NSLocalizedString("txt_extra_info_number_of_day_to_pregnancy", comment: ""), extraInfo!.distanceCurrentToBirthTerm)
    }
    
}
