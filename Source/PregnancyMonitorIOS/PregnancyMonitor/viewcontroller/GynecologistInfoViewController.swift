//
//  GycocologistInfoViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/22/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class GynecologistInfoViewController: BaseViewController, UITextFieldDelegate {

    @IBOutlet weak var nameTextField: UITextField!
    @IBOutlet weak var addressTextField: UITextField!
    var gynecologist: Gynecologist?
    var databaseManager: DatabaseManager!
    
    override func viewDidLoad() {
        super.viewDidLoad()
        nameTextField.delegate = self
        addressTextField.delegate = self
        databaseManager = DatabaseManager()
        // Do any additional setup after loading the view.
        //print("name=" + seletecPregnancy!.name!)
        // get gynecologist info
        if (selectedPregnancy != nil) {
            let gynecologists = databaseManager.getGynecologistInfo(pregnancy: selectedPregnancy!)
            if  gynecologists.count > 0{
                gynecologist = gynecologists[0]
                nameTextField.text = gynecologist?.name
                addressTextField.text = gynecologist?.address
                //print("pregnancy name=\(gynecologist?.pregnancy?.name)")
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

    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        if textField == nameTextField {
            addressTextField.becomeFirstResponder()
        } else if textField == addressTextField {
            addressTextField.resignFirstResponder()
        }
        return true
    }
    
    @IBAction func saveGycologisInfo(_ sender: Any) {
        if let name = nameTextField.text, !name.isEmpty,let address = addressTextField.text, !address.isEmpty, selectedPregnancy != nil {
            print("name=\(name), address=\(address)")
            if gynecologist != nil {
                // check to upate
                if name != gynecologist?.name || address != gynecologist?.address {
                    print("update")
                    gynecologist?.setValue(name, forKey: DbConstant.COLUMN_NAME)
                    gynecologist?.setValue(address, forKey: DbConstant.COLUMN_ADDRESS)
                    // update
                    if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
                        appDelegate.saveContext()
                    }
                } else {
                    print("not update")
                }
            } else {
                print("save new")
                // save new info
                gynecologist = databaseManager.insertGynecologistInfo(name: name, address: address, pregnancy: selectedPregnancy!)
            }
        } else {
            print("input is invalid")
            // show error dialog
            showDialog(title: NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_saving_gynecologist_info", comment: ""), handler: { action in
                // do nothing
            })
        }
    }
}
