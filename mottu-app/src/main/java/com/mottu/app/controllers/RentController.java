package com.mottu.app.controllers;

import com.mottu.app.dtos.requests.rent.RentRequestCreate;
import com.mottu.app.dtos.requests.rent.RentRequestUpdate;
import com.mottu.app.dtos.requests.rent.RentalRequestClose;
import com.mottu.app.dtos.responses.rent.RentResponse;
import com.mottu.app.exceptions.ResourceBadRequestException;
import com.mottu.app.exceptions.ResourceDatabaseException;
import com.mottu.app.exceptions.ResourceNotFoundException;
import com.mottu.app.services.RentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/rent")
public class RentController {

    @Autowired
    RentService rentService;

    @GetMapping("/list")
    public String listRents(Model model) throws ResourceDatabaseException {
        List<RentResponse> rents = rentService.readAllRent();
        model.addAttribute("rents", rents);
        return "rent/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("rentRequestCreate", new RentRequestCreate());
        return "rent/create";
    }

    @PostMapping
    public String createRent(@ModelAttribute RentRequestCreate rentRequestCreate, Model model) throws ResourceBadRequestException {
        rentService.createRent(rentRequestCreate);
        return "redirect:/rent";
    }

    @GetMapping("/{id}")
    public String viewRent(@PathVariable Long id, Model model) throws ResourceNotFoundException {
        Optional<RentResponse> rent = rentService.findRentById(id);
        model.addAttribute("rent", rent.orElse(null));
        return "rent/view";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) throws ResourceNotFoundException {
        Optional<RentResponse> rent = rentService.findRentById(id);
        model.addAttribute("rent", rent.orElse(null));
        RentRequestUpdate update = new RentRequestUpdate();
        return "rent/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateRent(@PathVariable Long id, @ModelAttribute RentRequestUpdate rentRequestUpdate) throws ResourceBadRequestException {
        rentService.updateRent(id, rentRequestUpdate);
        return "redirect:/rent";
    }

    @PostMapping("/{id}/delete")
    public String deleteRent(@PathVariable Long id) throws ResourceNotFoundException, ResourceDatabaseException {
        rentService.deleteRent(id);
        return "redirect:/rent";
    }

    @GetMapping("/{id}/client")
    public String findAllRentByClientId(@PathVariable Long id, Model model) throws ResourceNotFoundException, ResourceDatabaseException {
        List<RentResponse> rents = rentService.findAllRentByClientId(id);
        model.addAttribute("rents", rents);
        return "rent/list";
    }

    @GetMapping("/{id}/close")
    public String showCloseForm(@PathVariable Long id, Model model) throws ResourceNotFoundException {
        model.addAttribute("rentalRequestClose", new RentalRequestClose(
                null,
                0.0,
                null,
                null

        ));
        model.addAttribute("rentId", id);
        return "rent/close";
    }

    @PostMapping("/{id}/close")
    public String closeRental(@PathVariable Long id, @ModelAttribute RentalRequestClose rentalRequestClose) throws ResourceBadRequestException, ResourceNotFoundException {
        rentService.closeRental(id, rentalRequestClose);
        return "redirect:/rent";
    }
}
