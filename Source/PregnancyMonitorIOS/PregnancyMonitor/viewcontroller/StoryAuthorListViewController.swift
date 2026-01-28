//
//  StoryAuthorListViewController.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 8/31/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class StoryAuthorListViewController: BaseViewController, UITableViewDelegate, UITableViewDataSource {

    @IBOutlet weak var authorTableView: UITableView!
    let authors: [String] = ["Grimms Märchen 1", "Grimms Märchen 2", "Hans Christian Andersen", "Ludwig Bechstein", "Johann Wilhelm Wolf"]
    let fileNames: [String] = ["grimms_maerchen_1_stories", "grimms_maerchen_2_stories", "hans_christian_andersen_stories", "ludwig_bechstein_stories", "johann_wilhelm_wolf_stories"]
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        authorTableView.backgroundColor = UIColor(named: "FFE1F0")
    }
    
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        if let indexPath = authorTableView.indexPathForSelectedRow, let vc = segue.destination as? StoryListViewController {
            vc.selectedFileName = fileNames[indexPath.row]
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
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return authors.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cellIdentifier = "Story Cell"
        let cell = tableView.dequeueReusableCell(withIdentifier: cellIdentifier, for: indexPath) as! StoryTableViewCell
        cell.author.text = authors[indexPath.row]
        return cell
    }

}
