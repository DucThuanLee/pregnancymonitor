//
//  BirthViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/22/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class BirthViewController: BaseViewController, UITextFieldDelegate {

    @IBOutlet weak var nameTextField: UITextField!
    @IBOutlet weak var dateLabel: UILabel!
    @IBOutlet weak var timeLabel: UILabel!
    @IBOutlet weak var lengthTextField: UITextField!
    @IBOutlet weak var weightTextField: UITextField!
    var currentBirth: Birth?
    @IBOutlet weak var controlDatePickerTextField: UITextField!
    @IBOutlet weak var controlTimePickerTextField: UITextField!
    @IBOutlet weak var timeImageView: UIImageView!
    @IBOutlet weak var dateImageView: UIImageView!
    var databaseManager: DatabaseManager!
    var datePicker = UIDatePicker()
    var timePicker = UIDatePicker()
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        databaseManager = DatabaseManager()
        nameTextField.delegate = self
        lengthTextField.delegate = self
        weightTextField.delegate = self
        
        dateImageView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapDateIv(sender:))))
        timeImageView.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(tapTimeIv(sender:))))
        setUpDatePicker()
        setUpTimePicker()
        setUpLengthTextField()
        setUpWeightTextField()
        
        if selectedPregnancy != nil {
            currentBirth = databaseManager.getBirth(pregnancy: selectedPregnancy!)
            nameTextField.text = currentBirth?.name
            dateLabel.text = currentBirth?.date
            timeLabel.text = currentBirth?.time
            lengthTextField.text = currentBirth?.size
            //print("thuan weight=\(currentBirth?.weight)")
            weightTextField.text = currentBirth?.weight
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
    
    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == nameTextField {
            lengthTextField.becomeFirstResponder()
        }
        return true
    }
    
    func textFieldDidBeginEditing(_ textField: UITextField) {
        print("thuan textFieldDidBeginEditing")
    }
    
    func textFieldDidEndEditing(_ textField: UITextField) {
         print("thuan textFieldDidEndEditing")
    }
    
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        //print("thuan range]\(range.length), replacementStrin=\(string), length=\(textField.text?.count)")
    
        if (textField == lengthTextField || textField == weightTextField), let text = textField.text, text.count >= 4, !string.isEmpty  {
            //print("thuan text.count=\(text.count), range=\(range.length), replacementStrin=\(string)")
            return false
        }
        return true
    }

    @IBAction func saveBirth(_ sender: Any) {
        if (selectedPregnancy == nil) {
            print("thuan saveBirth selectedPregnancy == nil")
            return
        }
        if currentBirth == nil {
            // insert
            currentBirth = databaseManager.insertBirth(name: nameTextField.text ?? "", date: dateLabel.text ?? "", time: timeLabel.text ?? "", length: lengthTextField.text ?? "", weight: weightTextField.text ?? "", pregnancy: selectedPregnancy!)
        } else {
            // update
            var isUpdate: Bool = false
            if let name = currentBirth?.name, let input = nameTextField.text , name != input {
                currentBirth?.name = input
                isUpdate = true
            }
            if let date = currentBirth?.date, let input = dateLabel.text , date != input {
                currentBirth?.date = input
                isUpdate = true
            }
            if let time = currentBirth?.time, let input = timeLabel.text , time != input {
                currentBirth?.time = input
                isUpdate = true
            }
            if let length = currentBirth?.size, let input = lengthTextField.text , length != input {
                currentBirth?.size = input
                isUpdate = true
            }
            if let weight = currentBirth?.weight, let input = weightTextField.text , weight != input {
                currentBirth?.weight = input
                isUpdate = true
            }
            if isUpdate {
             databaseManager.updateBirth(birth: currentBirth!)
            } else {
                print("thuan not need updating")
            }
        }
    }
    
    func setUpDatePicker() {
        datePicker.datePickerMode = .date
        datePicker.preferredDatePickerStyle = .wheels
        let doneBtn = UIBarButtonItem(title: NSLocalizedString("btn_confirm", comment: ""), style: .plain, target: self, action: #selector(doneWithDatePicker))
        let cancelBtn = UIBarButtonItem(title: NSLocalizedString("btn_cancel", comment: ""), style: .plain, target: self, action: #selector(cancelDatePicker))
        let spaceBtn = UIBarButtonItem(barButtonSystemItem: UIBarButtonItem.SystemItem.flexibleSpace, target: nil, action: nil)
        let toolbar = UIToolbar()
        toolbar.sizeToFit()
        toolbar.setItems([cancelBtn, spaceBtn, doneBtn], animated: false)
        controlDatePickerTextField.inputView = datePicker
        controlDatePickerTextField.inputAccessoryView = toolbar
        controlDatePickerTextField.isHidden = true
    }
    
    // when user click confirm button
    @objc func doneWithDatePicker() {
        // get date
        let formatter = DateFormatter()
        formatter.dateFormat = "dd.MM.yyyy"
        let selectedDate = formatter.string(from: datePicker.date)
        print("selectedDate=\(selectedDate)")
        // end date picker
        self.view.endEditing(true)
        dateLabel.text = selectedDate
    }
    
    @objc func cancelDatePicker() {
        self.view.endEditing(true)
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
        controlTimePickerTextField.inputView = timePicker
        controlTimePickerTextField.inputAccessoryView = toolbar
        controlTimePickerTextField.isHidden = true
        
    }
    
    // when user click confirm button
    @objc func doneWithTimePicker() {
        // get time
        let formatter = DateFormatter()
        formatter.dateFormat = "HH:mm"
        let selectedTime = formatter.string(from: timePicker.date)
        print("seletedTime=\(selectedTime)")
        // end time picker
        self.view.endEditing(true)
        timeLabel.text = selectedTime
    }
    
    @objc func cancelTimePicker() {
        self.view.endEditing(true)
    }
    
    @objc func tapDateIv(sender : UITapGestureRecognizer) {
        print("tapBirthTermDateIv")
        controlDatePickerTextField.becomeFirstResponder()
    }
    
    @objc func tapTimeIv(sender : UITapGestureRecognizer) {
        print("tapLastPeriodDateIv")
        controlTimePickerTextField.becomeFirstResponder()
    }
    
    func setUpLengthTextField() {
        let doneBtn = UIBarButtonItem(title: NSLocalizedString("btn_confirm", comment: ""), style: .plain, target: self, action: #selector(hideNumberKeyboardOfLengthTF))
        let spaceBtn = UIBarButtonItem(barButtonSystemItem: UIBarButtonItem.SystemItem.flexibleSpace, target: nil, action: nil)
        let toolbar = UIToolbar()
        toolbar.sizeToFit()
        toolbar.setItems([spaceBtn, doneBtn], animated: false)
        lengthTextField.inputAccessoryView = toolbar
    }
    
    func setUpWeightTextField() {
        let doneBtn = UIBarButtonItem(title: NSLocalizedString("btn_confirm", comment: ""), style: .plain, target: self, action: #selector(hideNumberKeyboardOfWeightTF))
        let spaceBtn = UIBarButtonItem(barButtonSystemItem: UIBarButtonItem.SystemItem.flexibleSpace, target: nil, action: nil)
        let toolbar = UIToolbar()
        toolbar.sizeToFit()
        toolbar.setItems([spaceBtn, doneBtn], animated: false)
        weightTextField.inputAccessoryView = toolbar
    }
    
    @objc func hideNumberKeyboardOfLengthTF() {
       weightTextField.becomeFirstResponder()
    }
    
    @objc func hideNumberKeyboardOfWeightTF() {
        weightTextField.resignFirstResponder()
    }
}
