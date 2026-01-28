//
//  Utils.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/24/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import Foundation
class Utils {
    static func getPregnancyOrdinalNumber(pregnancies: [Pregnancy]) -> Int {
        var integerList: [Int]! = [1, 2, 3 ,4, 5]
        for p in pregnancies {
            let namePregnancy = p.name
            if let name = namePregnancy {
                let first = name[name.startIndex];
                print("firstCharacter=\(first)")
                if first.isNumber {
                    print("first character is Number")
                    let number = Int(String(first))
                    if let index = integerList.firstIndex(of: number!) {
                        print("remove number in list=\(number!)")
                        integerList.remove(at: index)
                    }
                }
            }
        }
        if integerList.count > 0{
            return integerList[0]
        }
        return 1
    }
    
    // get current date with format "dd.MM.yyyy"
    static func getCurrentDate() -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "dd.MM.yyyy"
        return formatter.string(from: Date())
    }
    
    // get time status, compare with seleted date and current date
    static func getTimeStatus(seleteDate: String) -> TimeStatus? {
        let splitDate: [String] = seleteDate.components(separatedBy: ".")
        if splitDate.count == 3 {
            let selectedYear: Int? = Int(splitDate[2])
            let selectedMonth: Int? = Int(splitDate[1])
            let selectedDay: Int? = Int(splitDate[0])
            if let sYear = selectedYear, let sMonth = selectedMonth, let sDay = selectedDay {
                return getTimeStatus(year: sYear, month: sMonth, day: sDay)
            }
        }
        return nil
    }
    
    // get time status, compare with seleted date and current date
    static func getTimeStatus(year: Int, month: Int, day: Int) -> TimeStatus? {
        // get current date
        let currentDate = Date()
        let calender = Calendar.current
        let cYear = calender.component(.year, from: currentDate)
        let cMonth = calender.component(.month, from: currentDate)
        let cDay = calender.component(.day, from: currentDate)
        //print("selected date=\(seleteDate)")
        print("selected date=\(day).\(month).\(year)")
        print("current date=\(cDay).\(cMonth).\(cYear)")
        if year < cYear {
            return TimeStatus.PAST
        } else if year == cYear {
            if month < cMonth {
                return TimeStatus.PAST
            } else if month == cMonth {
                if day < cDay {
                    return TimeStatus.PAST
                } else if day == cDay {
                    return TimeStatus.PRESENT
                } else {
                    return TimeStatus.FUTURE
                }
            } else {
                return TimeStatus.FUTURE
            }
        } else {
            return TimeStatus.FUTURE
        }
    }
    
    static func calculateLastPeriodFromBirthTerm(seleteDate: String) -> String? {
        let seletedDate: [Int]? = getDateIntArrFromDateString(date: seleteDate)
        if seletedDate != nil && seletedDate?.count == 3 {
            var year: Int = seletedDate![2]
            var month: Int = seletedDate![1]
            var dayOfMonth: Int = seletedDate![0]
            print("before year=\(year), month=\(month), dayOfMonth=\(dayOfMonth)")
            var totalDaysSub: Int = 0;
            while totalDaysSub < Constant.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM {
                let remainDays: Int = Constant.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM - totalDaysSub
                // get number of day in month
                if remainDays >=  dayOfMonth {
                    //subtract month or year
                    if month <= 1 {
                        month = 12
                        year -= 1
                    } else {
                        month -= 1
                    }
                    let dayInMonth: Int = getNumberOfDaysFromMonth(year, month)
                    if (remainDays >= dayInMonth) {
                        totalDaysSub += dayInMonth
                        // continues loop
                    } else {
                        totalDaysSub += remainDays
                        dayOfMonth = dayInMonth - (remainDays - dayOfMonth)
                        // exit loop
                        break;
                    }
                } else {
                    totalDaysSub += remainDays
                    // keep month and year
                    // sub day of month
                    dayOfMonth = dayOfMonth - remainDays
                    // exit
                    break
                }
            }
            print("totalDaysSub=\(totalDaysSub)")
            print("year=\(year), month=\(month), dayOfMonth=\(dayOfMonth)")
            return checkToNumber0AtBeginning(dayOfMonth) + "." + checkToNumber0AtBeginning(month) + "." + String(year);
        }
        return nil
    }
    
    static func calculateBirthTermFromLastPeriod(seleteDate: String) -> String? {
        let seletedDate: [Int]? = getDateIntArrFromDateString(date: seleteDate)
        if seletedDate != nil && seletedDate?.count == 3 {
            var year: Int = seletedDate![2]
            var month: Int = seletedDate![1]
            var dayOfMonth: Int = seletedDate![0]
            print("calculateBirthTermFromLastPeriod before year=\(year), month=\(month), dayOfMonth=\(dayOfMonth)")
            var totalDayAdded: Int = 0
            while ( totalDayAdded < Constant.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM) {
                let remainDays: Int = Constant.DISTANCE_DAYS_LAST_PERIOD_AND_BIRTH_TERM - totalDayAdded
                // get number of day in month
                let dayInMonth: Int = getNumberOfDaysFromMonth(year, month)
                if remainDays >=  dayInMonth {
                    totalDayAdded += dayInMonth
                    // increase month or year
                    if month < 12 {
                        month += 1
                    } else {
                        year += 1
                        month = 1
                    }
                } else {
                    if (dayInMonth - dayOfMonth) <  remainDays {
                        totalDayAdded += remainDays
                        dayOfMonth = remainDays - (dayInMonth - dayOfMonth)
                        // increase
                        if month < 12 {
                            month += 1
                        } else {
                            year += 1
                            month = 1
                        }
                        // exit
                        break
                    } else {
                        // not increase month or year
                        // only crease day
                        totalDayAdded += remainDays
                        dayOfMonth += remainDays
                        // exit loop
                        break
                    }
                }
            }
            print("calculateBirthTermFromLastPeriod totalDaysAdd=\(totalDayAdded)")
            print("calculateBirthTermFromLastPeriod year=\(year), month=\(month), dayOfMonth=\(dayOfMonth)")
            return checkToNumber0AtBeginning(dayOfMonth) + "." + checkToNumber0AtBeginning(month) + "." + String(year)
        }
        return nil
    }
    
    static func getNumberOfDaysFromMonth(_ year: Int, _ month: Int) -> Int {
        var numberOfDay: Int = 0;
        switch month {
        case 1, 3, 5, 7, 8, 10, 12:
            numberOfDay = 31
        case 4, 6, 9, 11:
            numberOfDay = 30
        case 2:
            if isLeapYear(year) {
                numberOfDay = 29
            } else {
                numberOfDay = 28
            }
        default:
            print("do nothing")
        }
        return numberOfDay
    }
    
    static func isLeapYear(_ year: Int) -> Bool {
        if year % 400 == 0 {
            return true;
        }
        if year % 4 == 0 && year % 100 != 0 {
            return true;
        }
        return false;
    }
    
    static func checkToNumber0AtBeginning(_ input: Int) -> String {
        if (input < 10) {
            return "0" + String(input);
        }
        return String(input);
    }
    
    static func getDateIntArrFromDateString(date: String) -> [Int]? {
        let splitDate: [String] = date.components(separatedBy: ".")
        if splitDate.count == 3 {
            let selectedYear: Int? = Int(splitDate[2])
            let selectedMonth: Int? = Int(splitDate[1])
            let selectedDay: Int? = Int(splitDate[0])
            if let sYear = selectedYear, let sMonth = selectedMonth, let sDayOfMonth = selectedDay {
                return [sDayOfMonth, sMonth, sYear]
            }
        }
        return nil
    }
    
    static func getBirthTermExtraInformation(birthTerm: BirthTerm) -> BirthTermExtraInformation? {
        let information = BirthTermExtraInformation()
        var splits: [Int]? = getDateIntArrFromDateString(date: birthTerm.birthTerm!)
        if splits != nil && splits?.count == 3 {
            let dayOfMonth = splits![0]
            let month = splits![1]
            let year = splits![2]
            information.birthTermRangePredict = calculatePredictBirthdayRange(year: year, month: month, dayOfMonth: dayOfMonth)
            information.distanceCurrentToBirthTerm = getDaysFromCurrentToBirthTerm(year: year, month: month, dayOfMonth: dayOfMonth)
        }
        splits = getDateIntArrFromDateString(date: birthTerm.lastPeriod!)
        if splits != nil && splits?.count == 3 {
            let dayOfMonth = splits![0]
            let month = splits![1]
            let year = splits![2]
            let numberOfDays = getDaysFromLastPeriodToCurrent(year: year, month: month, dayOfMonth: dayOfMonth)
            let weeks = getWeekOfPregnancy(numberOfDays: numberOfDays)
            let pregnancyTime = getPregnancyTime(numberOfDays: numberOfDays)
            information.weekOfPregnancy = weeks
            information.monthOfPregnancy = getMonthOfPregnancy(numberOfWeeks: weeks)
            information.trimester = getTrimester(numberOfWeeks: weeks)
            information.pregnancyTime = String(format: NSLocalizedString("txt_pregnancy_time_value", comment: ""), pregnancyTime[0], pregnancyTime[1])
        }
        return information;
    }
    
    // Calculate birth day range predict
    // Input is birth term
    static func calculatePredictBirthdayRange(year: Int, month: Int, dayOfMonth: Int) -> String {
        // birth term - 7
        var dayOfMonthSub = dayOfMonth
        var monthSub = month
        var yearSub = year
        if (dayOfMonthSub > 7) {
            dayOfMonthSub -= 7
        } else {
            if (monthSub <= 1) {
                // sub year
                yearSub -= 1
                monthSub = 12
            } else {
                monthSub -= 1
            }
            let dayInMonthSub = getNumberOfDaysFromMonth(yearSub, monthSub)
            dayOfMonthSub = dayInMonthSub - (7 - dayOfMonthSub)
            
        }
        let birthTermSub = checkToNumber0AtBeginning(dayOfMonthSub) + "." + checkToNumber0AtBeginning(monthSub) + "." + String(yearSub)
        print("birthTermSub=\(birthTermSub)")
        // birth term +7
        var dayOfMonthAdd = dayOfMonth
        var monthAdd = month
        var yearAdd = year
        let dayInMonthAdd = getNumberOfDaysFromMonth(yearAdd, monthAdd)
        if (dayOfMonthAdd + 7) > dayInMonthAdd {
            dayOfMonthAdd = 7 - (dayInMonthAdd - dayOfMonthAdd)
            // next month
            if monthAdd >= 12 {
                monthAdd = 1
                yearAdd += 1
            } else {
                monthAdd += monthAdd
            }
        } else {
            // in current month
            dayOfMonthAdd += 7
        }
        let birthTermAdd = checkToNumber0AtBeginning(dayOfMonthAdd) + "." + checkToNumber0AtBeginning(monthAdd) + "." + String(yearAdd)
        print("birthTermAdd=\(birthTermAdd)")
        return birthTermSub + " - " + birthTermAdd
    }
    
    // Input is birth term
    static func getDaysFromCurrentToBirthTerm(year: Int, month: Int, dayOfMonth: Int) -> Int {
        // get current date
        let currentDate = Date()
        let calender = Calendar.current
        let cYear = calender.component(.year, from: currentDate)
        let cMonth = calender.component(.month, from: currentDate)
        let cDayOfMonth = calender.component(.day, from: currentDate)
        var numberOfDays = 0
        let offset = dayOfMonth - cDayOfMonth
        if cYear == year {
            if cMonth < month {
                for i in cMonth..<month {
                    numberOfDays += getNumberOfDaysFromMonth(year, i)
                }
                numberOfDays += offset
            } else {
                // month = cMonth
                numberOfDays = offset
            }
        } else {
            // cYear < year
            for i in cMonth...12 {
                numberOfDays += getNumberOfDaysFromMonth(cYear, i)
            }
            for i in 1..<month {
                numberOfDays += getNumberOfDaysFromMonth(year, i)
            }
            numberOfDays += offset
        }
        print("numberOfDays=\(numberOfDays)")
        return numberOfDays
    }
    
    // Input is last period
    static func getDaysFromLastPeriodToCurrent(year: Int, month: Int, dayOfMonth: Int) -> Int {
        // get current date
        let currentDate = Date()
        let calender = Calendar.current
        let cYear = calender.component(.year, from: currentDate)
        let cMonth = calender.component(.month, from: currentDate)
        let cDayOfMonth = calender.component(.day, from: currentDate)
        var numberOfDays = 0
        let offset = cDayOfMonth - dayOfMonth
        if year == cYear {
            if (month < cMonth) {
                for i in month..<cMonth {
                    numberOfDays += getNumberOfDaysFromMonth(year, i)
                }
                numberOfDays += offset
            } else {
                // month = cMonth
                numberOfDays = offset
            }
        } else {
            // year < cYear
            for i in month...12 {
                numberOfDays += getNumberOfDaysFromMonth(year, i)
            }
            for i in 1..<cMonth {
                numberOfDays += getNumberOfDaysFromMonth(cYear, i)
            }
            numberOfDays += offset
        }
        print("numberOfDays=\(numberOfDays)")
        return numberOfDays
    }
    
    // Calculate week of pregnancy from number of days from last period to current
    static func getWeekOfPregnancy(numberOfDays: Int) -> Int {
        let weeks = numberOfDays / 7
        return (numberOfDays % 7) == 0 ? weeks : (weeks + 1)
    }
    
    // Get pregnancy time
    // first is weeks, second is extra day
    static func getPregnancyTime(numberOfDays: Int) -> [Int] {
        return [numberOfDays / 7, numberOfDays % 7]
    }
    
    // Calculate month of pregnancy from last period
    static func getMonthOfPregnancy(numberOfWeeks: Int) -> Int {
        let month = numberOfWeeks / 4
        return (numberOfWeeks % 4 == 0) ? month : (month + 1)
    }
    
    // Calculate trimester from number of weeks between last period and current day
    static func getTrimester(numberOfWeeks: Int) -> Int {
        if numberOfWeeks >= 1 && numberOfWeeks <= 13 {
            return 1
        } else if numberOfWeeks >= 14 && numberOfWeeks <= 27 {
            return 2
        } else {
            // numberOfWeeks >= 28 && numberOfWeeks <= 40
            return 3
        }
    }
    
    static func getDevelopmentFromJsonFile() -> [[String:Any]]? {
        if let url = Bundle.main.url(forResource: "development", withExtension: "json", subdirectory: "assets"){
            print("development.json file exist=\(url)")
            do {
                let data = try Data(contentsOf: url)
                let jsonData = try JSONSerialization.jsonObject(with: data, options: .allowFragments)
                if let dictionaries = jsonData as? [[String:Any]] {
                    print("count=\(dictionaries.count)")
                    return dictionaries
//                    for element in dictionaries {
//                        if let weekNumber = element["week"], let development = element["development"],
//                            let length = element["length"], let weight = element["weight"] {
//                            print("weekNumber=\(weekNumber), development=\(development), length=\(length) weight=\(weight)")
//                        }
//                    }
                }
            } catch {
                print("error=\(error.localizedDescription)")
            }
        } else {
             print("development.json file does not exist")
        }
        return nil
    }
    
    static func convertToTime(seconds: Double) -> String {
        let minute = Int(seconds / 60)
        //print("thuan minute=\(minute)")
        let second = Int(seconds - Double(minute * 60))
        var sSecond = ""
        if second < 10 {
            sSecond = "0" + String(second)
        } else {
            sSecond = String(second)
        }
         //print("thuan sSecond=\(sSecond)")
        return  String(minute) + ":" + sSecond
    }
    
    static func convertTimeToHourMinute(minutes: Int) -> String {
        if (minutes <= 0) {
            return "00:00"
        }
        let hour = minutes / 60
        var sHour: String
        if (hour < 10) {
            sHour = "0".appending(String(hour))
        } else {
            sHour = String(hour)
        }
        let min = minutes % 60
        var sMin: String
        if (min < 10) {
            sMin = "0".appending(String(min))
        } else {
            sMin = String(min)
        }
        print("thuan convertTimeToHourMinute=\(sHour + ":" + sMin)")
        return sHour + ":" + sMin
    }
    
    static func getTimerData() -> TimerData? {
        if let data = UserDefaults.standard.data(forKey: "timer_data") {
            do {
                let timerData = try JSONDecoder().decode(TimerData.self, from: data)
                print("thuan timerData=\(timerData)")
                return timerData
            } catch {
                print("thuan error=\(error)")
            }
        }
        return nil
    }
    
    static func saveTimerData(timeData: TimerData?) {
        do {
            let encodedData = try JSONEncoder().encode(timeData)
            UserDefaults.standard.set(encodedData, forKey: "timer_data")
        } catch {
            print("thuan error=\(error)")
        }
    }
}
