//
//  BaseViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/16/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class BaseViewController: UIViewController {

    // use when TableView Pregnancy is clicked
   var selectedPregnancy: Pregnancy?
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        // remove the title of back button on navigation bar
        navigationItem.backBarButtonItem = UIBarButtonItem(title: "Zurück", style: .plain, target: nil, action: nil)
        navigationItem.backBarButtonItem?.tintColor = UIColor.white
    }
    

    /*
    // MARK: - Navigation

    // In a storyboard-based application, you will often want to do a little preparation before navigation
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        // Get the new view controller using segue.destination.
        // Pass the selected object to the new view controller.
    }
    */
    
    // show general confirmation dialog
    func showDialog(title: String!, message: String!, handler: @escaping (UIAlertAction) -> Void) {
        let alert = UIAlertController(title: title, message: message, preferredStyle: .alert)
        switch message {
        case NSLocalizedString("dialog_msg_delete_pregnancy_confirmation", comment: ""),NSLocalizedString("dialog_msg_delete_appointment", comment: ""):
            let cancelAction = UIAlertAction(title: NSLocalizedString("btn_cancel", comment: ""), style: .default, handler: handler)
            let deleteAction = UIAlertAction(title: NSLocalizedString("btn_delete", comment: ""), style: .default, handler: handler)
            alert.addAction(cancelAction)
            alert.addAction(deleteAction)
        case NSLocalizedString("dialog_msg_edit_pregnancy_confirmation", comment: ""):
            let cancelAction = UIAlertAction(title: NSLocalizedString("btn_cancel", comment: ""), style: .default, handler: handler)
            let editAction = UIAlertAction(title: NSLocalizedString("btn_edit", comment: ""), style: .default, handler: handler)
            alert.addAction(cancelAction)
            alert.addAction(editAction)
        case NSLocalizedString("dialog_msg_over_registered_pregnancy_max", comment: ""),
             NSLocalizedString("dialog_msg_error_saving_gynecologist_info", comment: ""),
             NSLocalizedString("dialog_msg_error_no_birth_term", comment: ""),
             NSLocalizedString("dialog_msg_error_input_birth_term", comment: ""),
             NSLocalizedString("dialog_msg_error_input_birth_term_far_in_the_future", comment: ""),
             NSLocalizedString("dialog_msg_error_input_last_period",comment: ""),
             NSLocalizedString("dialog_msg_error_no_birth_term",comment: ""),
             NSLocalizedString("dialog_msg_error_input_appointment_date_in_the_past",comment: ""),
             NSLocalizedString("dialog_msg_error_input_appointment_date_invalid",comment: ""),
             NSLocalizedString("dialog_msg_error_input_appointment_duplicate",comment: ""),
             NSLocalizedString("dialog_msg_error_screen_unavailable",comment: ""):
            let confirmAction = UIAlertAction(title: NSLocalizedString("btn_confirm", comment: ""), style: .default, handler: handler)
            alert.addAction(confirmAction)
        default:
            print("No add action")
        }
        self.present(alert, animated: true, completion: nil)
    }

    // show pregnancy editing dialog with input
    func showPregnancyEditingDialog(title: String!, message: String!, configurationHandler: @escaping (UITextField) -> Void, handler: @escaping (UIAlertAction) -> Void) {
        let alert = UIAlertController(title: title, message: "", preferredStyle: .alert)
        switch message {
        case NSLocalizedString("dialog_msg_edit_pregnancy", comment: ""):
            alert.addTextField(configurationHandler: configurationHandler)
            let cancelAction = UIAlertAction(title: NSLocalizedString("btn_cancel", comment: ""), style: .default, handler: handler)
            let saveAction = UIAlertAction(title: NSLocalizedString("btn_save", comment: ""), style: .default, handler: handler)
            alert.addAction(cancelAction)
            alert.addAction(saveAction)
        default:
            print("No add action")
        }
        self.present(alert, animated: true, completion: nil)
    }

}
