//
//  PregnancyMainViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/22/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class PregnancyMainViewController: BaseViewController {

    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        //print("name=" + seletecPregnancy!.name!)
    }
    

    // MARK: - Navigation

    // In a storyboard-based application, you will often want to do a little preparation before navigation
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        // Get the new view controller using segue.destination.
        // Pass the selected object to the new view controller.
        if (segue.destination is AppointmentViewController) {
            print("thuan is AppointmentViewController")
            showDialog(title: NSLocalizedString("title_error", comment: ""), message: NSLocalizedString("dialog_msg_error_screen_unavailable", comment: ""), handler: {
                action -> Void in
            })
        }
        if segue.destination is BaseViewController {
            let bvc = segue.destination as! BaseViewController
            bvc.selectedPregnancy = selectedPregnancy
        }
    }

}
