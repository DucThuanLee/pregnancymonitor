//
//  TimerDialogViewController.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 09.09.22.
//  Copyright © 2022 THFamily. All rights reserved.
//

import Foundation
import UIKit

class TimerDialogViewController: UIViewController, UITextFieldDelegate {
    
    @IBOutlet weak var timeValueLabel: UILabel!
    @IBOutlet weak var timerSwitch: UISwitch!
    @IBOutlet weak var btn1: UIButton! // 30'
    @IBOutlet weak var btn2: UIButton! // 60'
    @IBOutlet weak var btn3: UIButton! // 90'
    @IBOutlet weak var btn4: UIButton! // 120'
    @IBOutlet weak var inputedValueTF: UITextField!
    var delegate: TimerDialogDelegate?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        
        inputedValueTF.delegate = self
        //timerSwitch.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(touchSwitch(sender:))))
        // init UI
        
        updateUI()
    }
    
    func updateUI() {
        if let data = Utils.getTimerData() {
            timerSwitch.setOn(data.isOn, animated: true)
            timeValueLabel.text = Utils.convertTimeToHourMinute(minutes: data.remainedMinutes)
            if (data.inputedValue == 0) {
                inputedValueTF.text = ""
            } else {
                inputedValueTF.text = String(data.inputedValue)
            }
            if data.inputedValue == 0 {
                switch(data.selectedMinutes) {
                case 30:
                    btn1.isSelected = true
                case 60:
                    btn2.isSelected = true
                case 90:
                    btn3.isSelected = true
                case 120:
                    btn4.isSelected = true
                default:
                    break
                    //print("thuan no select radio button")
                    // no select radio button
                }
            } // else no select radio button
        }
    }
    
//    @objc func touchSwitch(sender: UITapGestureRecognizer) {
//        print("thuan touch Switch")
//        if (timerSwitch.isOn) {
//            timerSwitch.setOn(false, animated: true)
//        } else {
//            timerSwitch.setOn(true, animated: true)
//        }
//    }
    
    @IBAction func valueChanged(_ sender: UISwitch) {
        print("thuan valueChange")
        if (sender.isOn) {
            timeValueLabel.text = Utils.convertTimeToHourMinute(minutes: 30)
            btn1.isSelected = true
        } else {
            timeValueLabel.text = "00:00"
            clearRadioButtons()
        }
        inputedValueTF.text = ""
    }
    
    @IBAction func touchBtn1(_ sender: Any) {
        print("thuan touchBtn1")
        updateUIWhenSelectedRadioButtons(toggleButton: btn1, noSelectedButtons: [btn2, btn3, btn4])
    }
    
    @IBAction func touchBtn2(_ sender: Any) {
        print("thuan touchBtn2")
        updateUIWhenSelectedRadioButtons(toggleButton: btn2, noSelectedButtons: [btn1, btn3, btn4])
    }
    
    @IBAction func touchBtn3(_ sender: Any) {
        print("thuan touchBtn3")
        updateUIWhenSelectedRadioButtons(toggleButton: btn3, noSelectedButtons: [btn1, btn2, btn4])
    }
    
    @IBAction func touchBtn4(_ sender: Any) {
        print("thuan touchBtn4")
        updateUIWhenSelectedRadioButtons(toggleButton: btn4, noSelectedButtons: [btn1, btn2, btn3])
    }
    
    @IBAction func cancel(_ sender: Any) {
        print("thuan cancel")
        // no change anything, no save new data
        dismiss(animated: true, completion: {
            self.delegate?.cancel()
        })
    }
    
    @IBAction func confirm(_ sender: Any) {
        print("thuan confirm")
        // save new data if have
        Utils.saveTimerData(timeData: getDataFromInput())
        dismiss(animated: true) {
            self.delegate?.confirm()
        }
        // update UI
        // start count down timer
    }
    
    @IBAction func textFieldEditingChanged(_ sender: UITextField) {
        //print("thuan textFieldEditingChanged text=\(sender.text)")
        if let text = sender.text {
            clearRadioButtons()
            if (text == "0" || text.isEmpty) {
                timeValueLabel.text = Utils.convertTimeToHourMinute(minutes: 0)
                timerSwitch.isOn = false
            } else {
                // enable switch
                timerSwitch.isOn = true
                timeValueLabel.text = Utils.convertTimeToHourMinute(minutes: Int(text) ?? 0)
            }
        }
    }
    
    /**
     *
     * - toggleButton: toggle state:
     * - noSelectedButtons: always set false
     */
    private func updateUIWhenSelectedRadioButtons(toggleButton: UIButton, noSelectedButtons: [UIButton]) {
        toggleButton.isSelected.toggle()
        for btn in noSelectedButtons {
            btn.isSelected = false
        }
        timerSwitch.isOn = true
        inputedValueTF.text = ""
        timeValueLabel.text = Utils.convertTimeToHourMinute(minutes: getSelectedMinutesFromRB())
        
    }
    
    private func getDataFromInput() -> TimerData {
        let isOnSwitch = timerSwitch.isOn
        var selectedMinutes: Int = 0
        let inputedTime = Int(inputedValueTF.text ?? "") ?? 0
        var remainedValue = inputedTime
        if (remainedValue == 0) {
            selectedMinutes = getSelectedMinutesFromRB()
            remainedValue = selectedMinutes
        }
        return TimerData(isOn: isOnSwitch, remainedMinutes: remainedValue, selectedMinutes: selectedMinutes, inputedValue: inputedTime)
        
    }
    
    private func getSelectedMinutesFromRB() -> Int {
        var selectedMinutes: Int
        if (btn1.isSelected) {
            selectedMinutes = 30
        } else if (btn2.isSelected) {
            selectedMinutes = 60
        } else if (btn3.isSelected) {
            selectedMinutes = 90
        } else if (btn4.isSelected) {
            selectedMinutes = 120
        } else {
            selectedMinutes = 0
        }
        return selectedMinutes
    }
    
    private func clearRadioButtons() {
        btn1.isSelected = false
        btn2.isSelected = false
        btn3.isSelected = false
        btn4.isSelected = false
    }
    
    // for textfield editing event
    func textFieldDidBeginEditing(_ textField: UITextField) {
        print("thuan textFieldDidBeginEditing")
    }
    func textFieldDidEndEditing(_ textField: UITextField) {
        print("thuan textFieldDidEndEditing")
    }
    func textField(_ textField: UITextField, shouldChangeCharactersIn range: NSRange, replacementString string: String) -> Bool {
        //print("thuan shouldChangeCharactersIn text=\(textField.text), string=\(string)")
        let text = textField.text ?? ""
        if text.count > 2 && !string.isEmpty {
            return false
        }
        return true
    }
    // for textfield editing event
}

protocol TimerDialogDelegate {
    func cancel()
    func confirm()
}

