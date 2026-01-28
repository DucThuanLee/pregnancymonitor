//
//  DatabaseManager.swift
//  PregnancyMonitor
//
//  Created by PRDCV on 5/27/19.
//  Copyright © 2019 THFamily. All rights reserved.
//

import Foundation

import UIKit
import CoreData

class DatabaseManager {
    // get Pregnancy from Dabatase, if there is no record -> inser one new record
    func getPregnanyFromDb() -> [Pregnancy]! {
        print("getPregnanyFromDb")
        var pregnancies = [Pregnancy]()
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
            let request: NSFetchRequest<Pregnancy> = Pregnancy.fetchRequest()
            let context = appDelegate.persistentContainer.viewContext
            do {
                pregnancies = try context.fetch(request)
                if (pregnancies.count == 0) {
                    // insert
                    let pregnancy = Pregnancy(context: context)
                    pregnancy.name = "1.Schwangerschaft"
                    appDelegate.saveContext()
                }
                pregnancies = try context.fetch(request)
            } catch {
        print("error=\(error.localizedDescription)")
            }
        }
        return pregnancies
    }
    
    // add new pregnancy to database
    func addPregnancyToDb(number: Int) -> Pregnancy? {
        print("addPregnancyToDb")
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
            let context = appDelegate.persistentContainer.viewContext
            let pregnancy = Pregnancy(context: context)
            pregnancy.name = String(number) + ".Schwangerschaft"
            appDelegate.saveContext()
            return pregnancy
        }
        return nil
    }
    
    func deletePregnancy(pregnancy: Pregnancy) {
        print("deletePregnancy")
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
            let context = appDelegate.persistentContainer.viewContext
            context.delete(pregnancy)
            appDelegate.saveContext()
        }
    }
    
    func insertGynecologistInfo(name: String, address: String, pregnancy: Pregnancy) -> Gynecologist? {
        print("addGynecologistInfo")
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
            let context = appDelegate.persistentContainer.viewContext
            //context.object(with: pregnancy.objectID)
            let gynecologist = Gynecologist(context: context)
            gynecologist.name = name
            gynecologist.address = address
            gynecologist.pregnancy = pregnancy
            appDelegate.saveContext()
            return gynecologist
        }
        return nil
    }
    
    func getGynecologistInfo(pregnancy: Pregnancy) -> [Gynecologist] {
        print("getGynecologistInfo")
        var gynecologists = [Gynecologist]()
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
            let request: NSFetchRequest<Gynecologist> = Gynecologist.fetchRequest()
            let context = appDelegate.persistentContainer.viewContext
            do {
//                var object = try context.existingObject(with: pregnancy.objectID)
//                if object != nil {
//                    print("existPregnancy")
//                    request.predicate = NSPredicate(format: "pregnancy=%@", pregnancy)
//                    try gynecologists = context.fetch(request)
//                }
                request.predicate = NSPredicate(format: "pregnancy=%@", pregnancy)
                try gynecologists = context.fetch(request)
            
            } catch {
                print("error=\(error.localizedDescription)")
            }
        }
        return gynecologists
    }
    
    func insertBirthTerm(birthTermDate: String, lastPeriodDate: String, pregnancy: Pregnancy) -> BirthTerm? {
        print("insertBirthTerm")
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
            let context = appDelegate.persistentContainer.viewContext
            //context.object(with: pregnancy.objectID)
            let birthTerm = BirthTerm(context: context)
            birthTerm.birthTerm = birthTermDate
            birthTerm.lastPeriod = lastPeriodDate
            birthTerm.pregnancy = pregnancy
            appDelegate.saveContext()
            return birthTerm
        }
        return nil
    }
    
    func getBirthTerm(prenancy: Pregnancy) -> [BirthTerm] {
        print("getBirthTerm()")
        var birthTerms = [BirthTerm]()
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
            let request: NSFetchRequest<BirthTerm> = BirthTerm.fetchRequest()
            let context = appDelegate.persistentContainer.viewContext
            request.predicate = NSPredicate(format: "pregnancy=%@", prenancy)
            do {
             try birthTerms = context.fetch(request)
            } catch {
                print("error=\(error.localizedDescription)")
            }
        }
        return birthTerms
    }
    
    // check exist record in development or not
    func isExistRecordInDevelopment() -> Bool {
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
            let request: NSFetchRequest<Development> = Development.fetchRequest()
            let context = appDelegate.persistentContainer.viewContext
            do {
                let developments = try context.fetch(request)
                print("count=\(developments.count)")
                return developments.count > 0
            } catch {
                print("error=\(error.localizedDescription)")
            }
        }
        return false
    }
    
    func insertDevelopment(developments: [[String:Any]]?) {
        if developments == nil {
             print("developments == nil")
            return
        }
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
            let context = appDelegate.persistentContainer.viewContext
            for element in developments! {
                let development = Development(context: context)
                development.week_number = element["week"] as! Int16
                development.content = element["development"] as? String
                development.length = element["length"] as! Double
                development.weight = element["weight"] as! Double
            }
            appDelegate.saveContext()
            print("finished insert development")
        }
    }
    
    func getDevelopmentByWeekNumber(weekNumber: Int16) -> Development? {
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
            let request: NSFetchRequest<Development> = Development.fetchRequest()
            let context = appDelegate.persistentContainer.viewContext
            do {
                request.predicate = NSPredicate(format: "week_number == \(weekNumber)")
                let developments = try context.fetch(request)
                if developments.count > 0 {
                    return developments[0]
                }
            } catch {
                print("error=\(error.localizedDescription)")
            }
        }
        return nil
    }
    
    func insertAppointment(date: String, time: String, pregnancy: Pregnancy) -> Appointment? {
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate){
            let context = appDelegate.persistentContainer.viewContext
            //context.object(with: pregnancy.objectID)
            let appointment = Appointment(context: context)
            appointment.date = date
            appointment.time = time
            appointment.pregnancy = pregnancy
            appDelegate.saveContext()
            return appointment
        }
        return nil
    }
    
    func getAppointments(prenancy: Pregnancy, completion: @escaping (_ resut: [Appointment]) -> Void) {
        print("current thread=\(Thread.current)")
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
        DispatchQueue.global(qos: .background).async {
            var appointments = [Appointment]()
            let context = appDelegate.persistentContainer.viewContext
            let request: NSFetchRequest<Appointment> = Appointment.fetchRequest()
            request.predicate = NSPredicate(format: "pregnancy=%@", prenancy)
            print("bg thread=\(Thread.current), isMan=\(Thread.current.isMainThread)")
            do {
                try appointments = context.fetch(request)
            } catch {
                print("error=\(error.localizedDescription)")
            }
            DispatchQueue.main.async {
                //for a1 in appointments {
                //    print("2 app date=\(a1.date!)")
                // }
                completion(appointments)
            }
        }
    
    }
    }
    
    func isExistAppointment(pregnancy: Pregnancy, date: String, time: String) -> Bool {
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
            let request: NSFetchRequest<Appointment> = Appointment.fetchRequest()
            let context = appDelegate.persistentContainer.viewContext
            request.predicate = NSPredicate(format: "pregnancy = %@ AND date = %@ AND time = %@", argumentArray: [pregnancy, date, time])
            do {
                let appointments: [Appointment] = try context.fetch(request)
                return appointments.count > 0
            } catch {
                print("error=\(error.localizedDescription)")
            }
        }
        return false
    }
    
    func deleteAppointment(appointment: Appointment) {
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
            let context = appDelegate.persistentContainer.viewContext
            context.delete(appointment)
            appDelegate.saveContext()
        }
    }
    
    func insertBirth(name: String, date: String, time: String, length: String, weight: String, pregnancy: Pregnancy) -> Birth? {
        if let appDelegate = UIApplication.shared.delegate as? AppDelegate {
            let context = appDelegate.persistentContainer.viewContext
            let birth = Birth(context: context)
            birth.name = name
            birth.date = date
            birth.time = time
            birth.size = length
            birth.weight = weight
            birth.pregnancy = pregnancy
            appDelegate.saveContext()
            return birth
        }
        return nil
    }
    
    func updateBirth(birth: Birth) {
        //print("thuan updateBirth weight=\(birth.weight)")
        if let appDelegate = UIApplication.shared.delegate as? AppDelegate {
            appDelegate.saveContext()
        }
    }
    
    func getBirth(pregnancy: Pregnancy) -> Birth? {
        var births = [Birth]()
        if let appDelegate = (UIApplication.shared.delegate as? AppDelegate) {
            let request: NSFetchRequest<Birth> = Birth.fetchRequest()
            let context = appDelegate.persistentContainer.viewContext
            request.predicate = NSPredicate(format: "pregnancy=%@", pregnancy)
            do {
                try births = context.fetch(request)
                if births.count > 0 {
                    return births[0]
                }
            } catch {
                print("error=\(error.localizedDescription)")
            }
        }
        return nil
    }
}
