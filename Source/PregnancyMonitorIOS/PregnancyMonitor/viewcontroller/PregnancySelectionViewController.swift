//
//  PregnancySelectionViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/16/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class PregnancySelectionViewController: BaseViewController, UITableViewDataSource, UITableViewDelegate {
    @IBOutlet weak var pregnancyTableView: UITableView!
    @IBOutlet weak var addBtn: UIButton!
    var pregnancies = [Pregnancy]()
    var databaseManager: DatabaseManager!
    
    @IBOutlet weak var heightStackView: NSLayoutConstraint!
    
    override func viewDidLoad() {
        super.viewDidLoad()
        //print("PregnancySelectionViewController viewDidLoad")
        databaseManager = DatabaseManager()
        // Do any additional setup after loading the view.
        // disable separator of table view
        //pregnancyTableView.separatorStyle = .none
        // disable click of row
        //pregnancyTableView.allowsSelection = false
        // set color of tableview to transparent
        pregnancyTableView.backgroundColor = UIColor.clear
        pregnancyTableView.backgroundView = nil
        // get pregnancy
        pregnancies = databaseManager.getPregnanyFromDb()
    }
    

    // MARK: - Navigationß

    // In a storyboard-based application, you will often want to do a little preparation before navigation
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        // Get the new view controller using segue.destination.
        // Pass the selected object to the new view controller.
        print("Before go to next screen")
        if let indexpath = pregnancyTableView.indexPathForSelectedRow {
            print("indexPathForSelectedRow=\(indexpath.row)")
            if segue.destination is BaseViewController {
                let vc = segue.destination as! BaseViewController
                vc.selectedPregnancy = pregnancies[indexpath.row]
            }
        }

    }
    
    // start callback for tableview
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        print("tableView count")
        return pregnancies.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cellIdentifier = "Pregnancy Cell"
        let cell = tableView.dequeueReusableCell(withIdentifier: cellIdentifier,
                                                 for: indexPath) as! PregnancyCellTableViewCell
        cell.backgroundColor = UIColor.clear
        cell.pregnancyLabel.text = pregnancies[indexPath.row].name
        //cell.pregnancyBtn?.setTitle(pregnancies[indexPath.row].name, for: .normal)
        // add event for button
        //cell.pregnancyBtn?.tag = indexPath.row
        //cell.pregnancyBtn?.addTarget(self, action: #selector(showPregnancyMainScreen(_:)), for: .touchUpInside)
        print("indexInTableView=\(indexPath.row)")
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        print("didSelectRowAt")
    }
    
    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        let editAction = UIContextualAction(style: .normal, title: NSLocalizedString("title_edit", comment: ""), handler: {
            (_, _, completion) -> Void in
            self.showDialog(title: NSLocalizedString("title_edit", comment: ""), message: NSLocalizedString("dialog_msg_edit_pregnancy_confirmation", comment: ""), handler: { (action) -> Void in
                if action.title! == NSLocalizedString("btn_edit", comment: "") {
                    var inputTextField: UITextField?
                    self.showPregnancyEditingDialog(title: NSLocalizedString("title_edit", comment: ""), message: NSLocalizedString("dialog_msg_edit_pregnancy", comment: ""), configurationHandler: {
                        textField in
                        inputTextField = textField
                        inputTextField?.text = self.pregnancies[indexPath.row].name
                    }) {
                        action in
                        if action.title! == NSLocalizedString("btn_save", comment: "") {
                            // editing dialog
                            if inputTextField != nil && !((inputTextField?.text!.isEmpty)!) {
                                print("save new name")
                                self.pregnancies[indexPath.row].setValue(inputTextField?.text, forKey: DbConstant.COLUMN_NAME)
                                // save to db
                                if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
                                    appDelegate.saveContext()
                                }
                                // reload tableview
                                tableView.reloadRows(at: [indexPath], with: .automatic)
                            } else {
                                print("not save new name")
                            }
                        }
                    }
                }
            })
            completion(true)
        })
        editAction.backgroundColor = UIColor.green
        let deleteAction = UIContextualAction(style: .destructive, title: NSLocalizedString("title_delete", comment: ""), handler: {
            (_, _, completion) -> Void in
            // show deletion dialog
            self.showDialog(title: NSLocalizedString("title_delete", comment: ""), message: NSLocalizedString("dialog_msg_delete_pregnancy_confirmation", comment: "")) {
                action in
                if action.title! == NSLocalizedString("btn_delete", comment: "") {
                    // delete button is clicked
                    // delete in database
                    self.databaseManager.deletePregnancy(pregnancy: self.pregnancies[indexPath.row])
                    // delete in tableView
                    self.pregnancies.remove(at: indexPath.row)
                    tableView.beginUpdates()
                    tableView.deleteRows(at: [indexPath], with: .fade)
                    tableView.endUpdates()

                } else {
                    // cancel button is clicked
                }
            }
            completion(true)
        })
        return UISwipeActionsConfiguration(actions: [deleteAction, editAction])
    }
//    func tableView(_ tableView: UITableView, editActionsForRowAt indexPath: IndexPath) -> [UITableViewRowAction]? {
//        // edit action
//        let editAction = UITableViewRowAction(style: .default, title: NSLocalizedString("title_edit", comment: ""), handler:{(action, index) -> Void in
//            self.showDialog(title: NSLocalizedString("title_edit", comment: ""), message: NSLocalizedString("dialog_msg_edit_pregnancy_confirmation", comment: ""), handler: { (action) -> Void in
//                if action.title! == NSLocalizedString("btn_edit", comment: "") {
//                    var inputTextField: UITextField?
//                    self.showPregnancyEditingDialog(title: NSLocalizedString("title_edit", comment: ""), message: NSLocalizedString("dialog_msg_edit_pregnancy", comment: ""), configurationHandler: {
//                        textField in
//                        inputTextField = textField
//                        inputTextField?.text = self.pregnancies[indexPath.row].name
//                    }) {
//                        action in
//                        if action.title! == NSLocalizedString("btn_save", comment: "") {
//                            // editing dialog
//                            if inputTextField != nil && !((inputTextField?.text!.isEmpty)!) {
//                                print("save new name")
//                                self.pregnancies[indexPath.row].setValue(inputTextField?.text, forKey: DbConstant.COLUMN_NAME)
//                                // save to db
//                                if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
//                                    appDelegate.saveContext()
//                                }
//                                // reload tableview
//                                tableView.reloadRows(at: [index], with: .automatic)
//                            } else {
//                                print("not save new name")
//                            }
//                        }
//                    }
//                }
//            })
//        })
//        editAction.backgroundColor = UIColor.green
//        let deleteAction = UITableViewRowAction(style: .default, title: NSLocalizedString("title_delete", comment: ""), handler:{(action, index) -> Void in
//            // show deletion dialog
//            self.showDialog(title: NSLocalizedString("title_delete", comment: ""), message: NSLocalizedString("dialog_msg_delete_pregnancy_confirmation", comment: "")) {
//                action in
//                if action.title! == NSLocalizedString("btn_delete", comment: "") {
//                    // delete button is clicked
//                    // delete in database
//                    self.databaseManager.deletePregnancy(pregnancy: self.pregnancies[indexPath.row])
//                    // delete in tableView
//                    self.pregnancies.remove(at: indexPath.row)
//                    tableView.beginUpdates()
//                    tableView.deleteRows(at: [indexPath], with: .fade)
//                    tableView.endUpdates()
//
//                } else {
//                    // cancel button is clicked
//                }
//
//            }
//        })
//        return [deleteAction, editAction]
//    }
    
    func tableView(_ tableView: UITableView, willDisplay cell: UITableViewCell, forRowAt indexPath: IndexPath) {
        heightStackView.constant = tableView.contentSize.height + addBtn.bounds.height + cell.bounds.height
         print("willDisplay row=\(indexPath.row), heightStackView=\(heightStackView.constant)")
    }
    // end callback for tableview
    
    // call when add button is clicked
    @IBAction func addPregnancy(_ sender: UIButton) {
        print("Add button is clicked")
        // add new Pregnancy to tableview
        if pregnancies.count >= Constant.MAX_ADDED_PREGNANCIES {
            print("show error dialog")
            showDialog(title: NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_over_registered_pregnancy_max", comment: ""), handler: {
                action in
                print("dialog btn is clicked")
            })
        } else {
           print("add new pregnancy")
            let number = Utils.getPregnancyOrdinalNumber(pregnancies: pregnancies)
            print("number=\(number)")
            let pregnancy = databaseManager.addPregnancyToDb(number: number)
            if pregnancy != nil {
                pregnancies.append(pregnancy!)
                // reload table
                print("count=\(pregnancies.count)")
                let indexPath = IndexPath(row: pregnancies.count - 1, section: 0)
                pregnancyTableView.beginUpdates()
                pregnancyTableView.insertRows(at: [indexPath], with: .automatic)
                pregnancyTableView.endUpdates()
            }
        }
    }

}
