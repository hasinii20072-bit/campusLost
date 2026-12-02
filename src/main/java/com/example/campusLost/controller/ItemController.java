package com.example.campusLost.controller;

import com.example.campusLost.Entity.ClaimRequest;
import com.example.campusLost.Entity.Item;
import com.example.campusLost.repository.ClaimRepository;
import com.example.campusLost.repository.ItemRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class ItemController {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ClaimRepository claimRepository;

    // 1. Dashboard View
    @GetMapping("/")
    public String viewHomePage(Model model) {
        model.addAttribute("items", itemRepository.findAll());
        model.addAttribute("claims", claimRepository.findAll());
        model.addAttribute("newItem", new Item());
        model.addAttribute("newClaim", new ClaimRequest());
        return "index";
    }

    // 2. Report Lost/Found Item
    @PostMapping("/save")
    public String saveItem(@ModelAttribute("newItem") Item newItem) {
        itemRepository.save(newItem);
        return "redirect:/";
    }

    // 3. Claim Submission (Proof-of-Ownership)
    @PostMapping("/claims/submit")
    public String submitClaim(
            @RequestParam("itemId") Long itemId,
            @RequestParam("claimerName") String claimerName,
            @RequestParam("claimerStudentId") String claimerStudentId,
            @RequestParam(name = "contactInfo", required = false) String contactInfo,
            @RequestParam("proofDescription") String proofDescription) {

        ClaimRequest claim = new ClaimRequest();
        claim.setItemId(itemId);
        claim.setClaimerName(claimerName);
        claim.setClaimerStudentId(claimerStudentId);
        claim.setContactInfo(contactInfo);
        claim.setProofDescription(proofDescription);
        
        claimRepository.save(claim);

        // Item status update to CLAIM_PENDING
        Item item = itemRepository.findById(itemId).orElse(null);
        if (item != null) {
            item.setStatus("CLAIM_PENDING");
            itemRepository.save(item);
        }

        return "redirect:/";
    }

    // 4. Finder Review: Approve / Reject with strict ID validation
    // 4. Finder Review: Approve / Reject with strict ID validation
    @Transactional
    @PostMapping("/claims/{id}/review")
    public String reviewClaim(@PathVariable Long id,@RequestParam String reviewerStudentId,@RequestParam String action,RedirectAttributes redirectAttributes) {
       ClaimRequest claim = claimRepository.findById(id).orElseThrow();
       Item item = itemRepository.findById(claim.getItemId()).orElseThrow();
       // 1. FIRST: Check if the entered Student ID matches the original reporter's ID
       // (This runs BEFORE checking whether action is APPROVE or REJECT)
       if (!item.getReporterStudentId().equals(reviewerStudentId)) {
           redirectAttributes.addFlashAttribute("error", "Invalid Student ID! You are not authorized to approve or reject this claim.");
           return "redirect:/";
        }
      // 2. SECOND: Only if ID matches, allow Approve or Reject
      if ("APPROVE".equalsIgnoreCase(action)) {
           claim.setStatus("APPROVED");
           item.setStatus("RESOLVED");
           itemRepository.save(item);
        }
      else if ("REJECT".equalsIgnoreCase(action)) {
           claim.setStatus("REJECTED");
         }
      claimRepository.save(claim);
      return "redirect:/";
    }

    // 5. Multi-Level Dispute Escalation (To Admin / Security Desk)
    @PostMapping("/claims/{id}/dispute")
    public String raiseDispute(@PathVariable Long id) {
        ClaimRequest claim = claimRepository.findById(id).orElseThrow();
        claim.setStatus("DISPUTED");
        claimRepository.save(claim);
        return "redirect:/";
    }
    @GetMapping("/clear-data")
    public String clearData() {
       claimRepository.deleteAll();
       itemRepository.deleteAll();
       return "redirect:/";
    }
}   