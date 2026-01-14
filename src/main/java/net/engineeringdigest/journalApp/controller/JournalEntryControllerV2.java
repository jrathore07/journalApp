package net.engineeringdigest.journalApp.controller;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.service.JournalEntityService;
import net.engineeringdigest.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RequestMapping("/journal")
@RestController
public class JournalEntryControllerV2 {
    @Autowired
    private JournalEntityService  journalEntityService;
    @Autowired
    private UserService userService;
    @GetMapping
    public ResponseEntity<?> getAllJournalEntriesOfUser() {
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = userService.findByUserName(userName);

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("User not found: " + userName);
        }
        System.out.println("Request received for user: " + userName);


        System.out.println("User fetched from DB: " + user);

        List<JournalEntry> journalEntryList = user.getJournalEntries();

        if (journalEntryList == null || journalEntryList.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        return ResponseEntity.ok(journalEntryList);


    }

    @PostMapping
    public ResponseEntity<JournalEntry> createEntry(@RequestBody JournalEntry myEntry) {

        try {
            org.springframework.security.core.Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
            String userName = authentication.getName();

            journalEntityService.saveEntry(myEntry,userName);
          return new ResponseEntity<>(HttpStatus.CREATED);
      }
      catch (Exception e) {
          return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
      }

    }
    @GetMapping("id/{myId}")
    public ResponseEntity<JournalEntry> getEntryById(@PathVariable ObjectId myId){
        org.springframework.security.core.Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user =userService.findByUserName(userName);
        List<JournalEntry> collect =user.getJournalEntries().stream().filter(x -> x.getId().equals(myId)).collect(Collectors.toList());
       if(!collect.isEmpty()){
           Optional<JournalEntry> journalEntry=journalEntityService.findById(myId);
           if(journalEntry.isPresent()){
               return new ResponseEntity<>(journalEntry.get(), HttpStatus.OK);
           }
       }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
   @DeleteMapping("id/{myId}")
   public ResponseEntity<JournalEntry> deleteEntryById(@PathVariable ObjectId myId){
        org.springframework.security.core.Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        journalEntityService.deleteById(myId,userName);
        return new ResponseEntity<>(HttpStatus.OK);
   }


    @PutMapping("id/{myId}")
    public ResponseEntity<?> updateById(@PathVariable ObjectId myId,@RequestBody JournalEntry newEntry){
        org.springframework.security.core.Authentication authentication =SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user =userService.findByUserName(userName);
        List<JournalEntry> collect =user.getJournalEntries().stream().filter(x -> x.getId().equals(myId)).collect(Collectors.toList());

        if(!collect.isEmpty()){
            Optional<JournalEntry> journalEntry=journalEntityService.findById(myId);
            if(journalEntry.isPresent()){
                JournalEntry old=journalEntry.get();
                if(old!=null){
                    old.setTitle(newEntry.getTitle()!=null && !newEntry.getTitle().isEmpty() ? newEntry.getTitle() : old.getTitle());
                    old.setContent(newEntry.getContent()!=null && !newEntry.getContent().isEmpty() ? newEntry.getContent() : old.getContent());
                    journalEntityService.saveEntry(old);
                    return new ResponseEntity<>(HttpStatus.OK);
                }
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }


        return new ResponseEntity<>(HttpStatus.NOT_FOUND);


    }
}

