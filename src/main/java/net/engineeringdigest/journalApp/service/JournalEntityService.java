package net.engineeringdigest.journalApp.service;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.JournalEntityRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class JournalEntityService{
    @Autowired
    private JournalEntityRepository journalEntityRepository;

    @Autowired
    private UserService userService;
    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName){
       try {
           User user=userService.findByUserName(userName);
           journalEntry.setDate(LocalDateTime.now());
           JournalEntry saved = journalEntityRepository.save(journalEntry);
           user.getJournalEntries().add(saved);
          // user.setUserName(null);
           userService.saveEntry(user);
       }
       catch (Exception e) {
           e.printStackTrace();
       }

    }

    public void saveEntry(JournalEntry journalEntry){

       journalEntityRepository.save(journalEntry);
    }
    public List<JournalEntry> getAll(){
        return journalEntityRepository.findAll();
    }
    public Optional<JournalEntry> findById(ObjectId Id){
        return journalEntityRepository.findById(Id);
    }
    public boolean deleteById(ObjectId id, String userName) {

        User user = userService.findByUserName(userName);

        if (user == null) {
            return false; // user not found
        }

        if (user.getJournalEntries() == null) {
            return false; // no journal list present
        }

        boolean removed =
                user.getJournalEntries()
                        .removeIf(entry -> entry.getId().equals(id));

        if (!removed) {
            return false; // entry not found for this user
        }

        userService.saveEntry(user);   // update user list
        journalEntityRepository.deleteById(id); // delete from DB

        return true;
    }

//    public List<JournalEntry> findByUserName(String userName) {
//        return
//
//    }

}

