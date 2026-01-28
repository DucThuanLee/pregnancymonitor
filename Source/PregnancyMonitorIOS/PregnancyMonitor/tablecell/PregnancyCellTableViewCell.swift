//
//  PregnancyCellTableViewCell.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/17/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import UIKit

class PregnancyCellTableViewCell: UITableViewCell {
    
    @IBOutlet weak var pregnancyLabel: UILabel!
    
    override func awakeFromNib() {
        super.awakeFromNib()
        // Initialization code
    }

    override func setSelected(_ selected: Bool, animated: Bool) {
        super.setSelected(selected, animated: animated)

        // Configure the view for the selected state
    }

}
