//
//  StoryListViewController.swift
//  PregnancyMonitor
//
//  Created by Duc Thuan Le on 7/27/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class StoryListViewController: BaseViewController, UITableViewDelegate, UITableViewDataSource {

    @IBOutlet weak var storyTableView: UITableView!
    var selectedFileName: String!
    var stories: [Story] = []
    
    override func viewDidLoad() {
        super.viewDidLoad()
        // Do any additional setup after loading the view.
        print("thuan selectedFileName=\(selectedFileName ?? "invalid")")
        storyTableView.backgroundColor = UIColor(named: "FFE1F0")
        storyTableView.delegate = self
        storyTableView.dataSource = self
        
        parseStoryFile()
    }
    
    override func prepare(for segue: UIStoryboardSegue, sender: Any?) {
        if let indexPath = storyTableView.indexPathForSelectedRow, let vc = segue.destination as? StoryDetailViewController {
            let story = stories[indexPath.row]
            // save pos and title
            UserDefaults.standard.set(indexPath.row, forKey: Constant.SAVE_STORY_POS)
            UserDefaults.standard.set(story.title, forKey: Constant.SAVE_STORY_TITLE)
            vc.selectedStory = story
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
        return stories.count
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cellIdentifier = "Story Cell"
        let cell = tableView.dequeueReusableCell(withIdentifier: cellIdentifier, for: indexPath) as! StoryTableViewCell
        cell.storyName.text = stories[indexPath.row].title
        return cell
    }
    
    func parseStoryFile() {
        DispatchQueue.global(qos: .background).async {
            if let url = Bundle.main.url(forResource: self.selectedFileName, withExtension: "json", subdirectory: "assets"){
                print("thuan file exist=\(url) isMainThread=\(Thread.current.isMainThread)")
                do {
                    let data = try Data(contentsOf: url)
                    let jsonData = try JSONSerialization.jsonObject(with: data, options: .allowFragments)
                    if let dictionaries = jsonData as? [[String:String]] {
                        print("count=\(dictionaries.count)")
                        for element in dictionaries {
                            self.stories.append(Story(title: element["title"] ?? "", content: element["content"] ?? "", quote: element["quote"] ?? ""))
                        }
                        DispatchQueue.main.async {
                            print("thuan stories.count=\(self.stories.count), MainThread=\(Thread.current.isMainThread)")
                            self.storyTableView.reloadData()
                            // get from user default
                            let pos = UserDefaults.standard.integer(forKey: Constant.SAVE_STORY_POS)
                            let title = UserDefaults.standard.string(forKey: Constant.SAVE_STORY_TITLE)
                            print("thuan get pos=\(pos)")
                            if pos < self.stories.count && title != nil && self.stories[pos].title == title! {
                                self.storyTableView.scrollToRow(at: IndexPath(row: pos, section: 0), at: .none, animated: true)
                                self.storyTableView.selectRow(at: IndexPath(row: pos, section: 0), animated: true, scrollPosition: .none)
                            }
                        }
                        
                    }
                    
                }catch {
                        print("error=\(error.localizedDescription)")
                }
            } else {
                print("development.json file does not exist")
            }
        }
    }

}
