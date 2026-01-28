//
//  PregnancyCourseViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/22/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit
import WebKit

class PregnancyCourseViewController: BaseViewController {

    @IBOutlet weak var pregnancyCourseWv: WKWebView!
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        // add custom back und overrite back action
        // hide default back action
        //navigationItem.hidesBackButton = true
        let newBack = UIBarButtonItem(title: "Zurück", style: .plain, target: self, action: #selector(backAction(sender:)))
        navigationItem.leftBarButtonItem = newBack
        navigationItem.leftBarButtonItem?.tintColor = UIColor.white
        //navigationItem.leftBarButtonItem?.target = self
        //navigationItem.leftBarButtonItem?.action = #selector(backAction(sender:))
        setUpWebView()
    }
    

    /*
    // MARK: - Navigation

    // In a storyboard-based application, you will often want to do a little preparation before navigation
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        // Get the new view controller using segue.destination.
        // Pass the selected object to the new view controller.
    }
    */

    func setUpWebView() {
        if let url = Bundle.main.url(forResource: "schverlauf", withExtension: "html", subdirectory: "assets/Schwangerschaft"){
            print("schverlauf.html exists")
            let request = URLRequest(url: url)
            pregnancyCourseWv.load(request)
        }
    }
    
    @objc func backAction(sender: UIBarButtonItem) {
        print("Back is clicked")
        if pregnancyCourseWv.canGoBack {
            pregnancyCourseWv.goBack()
        } else {
            self.navigationController?.popViewController(animated: true)
        }
    }
    
}
