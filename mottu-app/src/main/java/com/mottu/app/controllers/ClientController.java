package com.mottu.app.controllers;

import com.mottu.app.dtos.requests.ClientRequest;
import com.mottu.app.dtos.responses.ClientResponse;
import com.mottu.app.exceptions.ResourceDatabaseException;
import com.mottu.app.exceptions.ResourceExistsException;
import com.mottu.app.exceptions.ResourceNotFoundException;
import com.mottu.app.services.ClientService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/clients")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @GetMapping("/list")
    public String listClients(Model model) {
        List<ClientResponse> clients = clientService.listAllClients();
        model.addAttribute("clients", clients);
        return "clients/list";
    }

    @GetMapping("/new")
    public String newClient(Model model) {
        model.addAttribute("clientRequest", new ClientRequest());
        return "clients/new";
    }

    @PostMapping
    public String saveClient(@ModelAttribute("clientRequest") @Valid ClientRequest clientRequest, Model model) {
        try {
            clientService.createClient(clientRequest);
            return "redirect:/clients/list";
        } catch (ResourceDatabaseException | ResourceExistsException | ResourceNotFoundException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("clientRequest", clientRequest);
            return "clients/new";
        }
    }

    @GetMapping("/edit/{id}")
    public ModelAndView editClientForm(@PathVariable Long id, Model model) throws ResourceDatabaseException, ResourceNotFoundException {
        ClientResponse client = clientService.findClientById(id);

        ClientRequest clientRequest = new ClientRequest();
        clientRequest.setPersonType(client.personType());
        clientRequest.setNaturalPersonName(client.naturalPersonName());
        clientRequest.setCpf(client.cpf());

        Date dateBirth = client.dateBirth();
        LocalDate localDateBirth = null;
        if (dateBirth != null) {
            localDateBirth = dateBirth.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        clientRequest.setDateBirth(localDateBirth);

        clientRequest.setGender(client.gender());
        clientRequest.setEmail(client.email());
        clientRequest.setCep(client.cep());
        clientRequest.setEndereco(client.endereco());
        clientRequest.setDrivers_license_number(client.drivers_license_number());

        ModelAndView mv = new ModelAndView("clients/edit");
        mv.addObject("clientRequest", clientRequest);
        mv.addObject("id", id);
        return mv;
    }

    @PostMapping("/update/{id}")
    public ModelAndView updateClient(@PathVariable Long id, @ModelAttribute("clientRequest") @Valid ClientRequest clientRequest) throws Exception {
        clientService.updateClient(id, clientRequest);
        return new ModelAndView("redirect:/clients/list");
    }

    @GetMapping("/{id}")
    public ModelAndView clientDetails(@PathVariable Long id) throws ResourceDatabaseException, ResourceNotFoundException {
        ClientResponse client = clientService.findClientById(id);
        ModelAndView mv = new ModelAndView("clients/details");
        mv.addObject("client", client);
        return mv;
    }

    @GetMapping("/delete/{id}")
    public ModelAndView deleteClient(@PathVariable Long id) throws Exception {
        clientService.deleteClient(id);
        return new ModelAndView("redirect:/clients/list");
    }
}