//
//  ViewController.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/16/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class MainMenuViewController: BaseViewController {
    var databaseManager: DatabaseManager!
    
    @IBOutlet weak var pregnancyButton: UIButton!
    
    override func viewDidLoad() {
        super.viewDidLoad()
        databaseManager = DatabaseManager()
        // Do any additional setup after loading the view.
        // set background image
        //let backgroundImage: UIImage! = UIImage(named: "cover_bar.png")
        let backgroundImage = UIImage(named: "cover_bar.png")?.resizableImage(withCapInsets: UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0), resizingMode: .stretch)
        if #available(iOS 13.0, *) {
            print("thuan @available iOS 13")
            let appearance = UINavigationBarAppearance()
            appearance.backgroundImage = backgroundImage
            navigationController?.navigationBar.standardAppearance = appearance
            navigationController?.navigationBar.scrollEdgeAppearance = appearance
        } else {
            navigationController?.navigationBar.setBackgroundImage(backgroundImage, for: .default)
        }
        //navigationController?.navigationBar.isTranslucent = false
        //let gesture = UITapGestureRecognizer(target: self, action: #selector(self.touchStoryImageView(gesture:)))
        //storyImageView.addGestureRecognizer(gesture)
        //storyImageView.isUserInteractionEnabled = true
        
        //pregnancyButton.imageView?.contentMode = UIView.ContentMode.scaleAspectFit
        
        if !databaseManager.isExistRecordInDevelopment() {
         print("insert development record")
            databaseManager.insertDevelopment(developments: Utils.getDevelopmentFromJsonFile())
        }
    }
    
//    @objc func touchStoryImageView(gesture : UITapGestureRecognizer) {
//        print("touchStoryImageView state")
//        storyImageView.isHighlighted = true
//        switch gesture.state {
//        case UIGestureRecognizer.State.began:
//            print("touchStoryImageView began")
//            storyImageView.isHighlighted = true
//        default:
//              print("touchStoryImageView other")
//            storyImageView.isHighlighted = false
//        }
//    }
}

