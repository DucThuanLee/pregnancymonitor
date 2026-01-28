//
//  DevelopmentViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/22/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class DevelopmentViewController: BaseViewController {

    var databaseManager: DatabaseManager!
    
    @IBOutlet weak var pregnancyWeekLabel: UILabel!
    @IBOutlet weak var lengthLabel: UILabel!
    @IBOutlet weak var weightLabel: UILabel!
    @IBOutlet weak var developmentContentLabel: UILabel!
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        databaseManager = DatabaseManager()
        if selectedPregnancy != nil {
            let birthTermList: [BirthTerm] = databaseManager.getBirthTerm(prenancy: selectedPregnancy!)
            if birthTermList.count > 0 {
                if let extraInfos = Utils.getBirthTermExtraInformation(birthTerm: birthTermList[0]) {
                    pregnancyWeekLabel.text = String(format: NSLocalizedString("txt_pregnancy_in_woche", comment: ""), Int16(extraInfos.weekOfPregnancy))
                    if let development = databaseManager.getDevelopmentByWeekNumber(weekNumber: Int16(extraInfos.weekOfPregnancy)) {
                        lengthLabel.text = String(format: NSLocalizedString("txt_length", comment: ""), development.length)
                        weightLabel.text = String(format: NSLocalizedString("txt_weight", comment: ""), development.weight)
                        developmentContentLabel.text = development.content
                    }
                }
                
            } else {
                // show error dialog
                showDialog(title: NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_no_birth_term", comment: ""), handler: {
                    action in
                    // back to prev view controller
                    self.navigationController?.popViewController(animated: true)
                })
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

}
