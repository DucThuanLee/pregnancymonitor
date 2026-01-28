//
//  StoryDetailViewController.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 7/27/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class StoryDetailViewController: BaseViewController {
    
    @IBOutlet weak var titleLabel: UILabel!
    @IBOutlet weak var quoteLabel: UILabel!
    @IBOutlet weak var contentTextView: UITextView!
    @IBOutlet weak var storyContentHeight: NSLayoutConstraint!
    @IBOutlet weak var scrollView: UIScrollView!
    var selectedStory: Story!
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        //contentLabel.sizeToFit()
        //print("thuan content=\(selectedStory.content)")
        titleLabel.text = selectedStory.title
        quoteLabel.text = selectedStory.quote
        contentTextView.text = selectedStory.content
        storyContentHeight.constant = scrollView.frame.height - titleLabel.frame.height - quoteLabel.frame.height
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
