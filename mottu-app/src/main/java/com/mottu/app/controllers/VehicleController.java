package com.mottu.app.controllers;

import com.mottu.app.dtos.requests.VehicleRequest;
import com.mottu.app.dtos.responses.VehicleResponse;
import com.mottu.app.exceptions.ResourceDatabaseException;
import com.mottu.app.exceptions.ResourceExistsException;
import com.mottu.app.exceptions.ResourceNotFoundException;
import com.mottu.app.services.CategoryService;
import com.mottu.app.services.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controlador para operações de veículos usando Thymeleaf.
 */
@Controller
@RequestMapping("/vehicle")
public class VehicleController {

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private CategoryService categoryService;

    /**
     * Exibe o formulário de criação de veículo.
     */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("vehicleRequest", new VehicleRequest());
        return "vehicle/create";
    }

    /**
     * Cria um novo veículo.
     */
    @PostMapping
    public String createVehicle(@ModelAttribute VehicleRequest vehicleRequest, Model model)
            throws ResourceExistsException, ResourceNotFoundException {
        VehicleResponse savedVehicle = vehicleService.createVehicle(vehicleRequest);
        model.addAttribute("vehicle", savedVehicle);
        return "vehicle/detail";
    }

    /**
     * Lista todos os veículos.
     */
    @GetMapping
    public String readAllVehicles(Model model) {
        List<VehicleResponse> vehicleResponses = vehicleService.readAllVehicle();
        model.addAttribute("vehicles", vehicleResponses);
        return "vehicle/list";
    }

    /**
     * Exibe o formulário de edição de veículo.
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) throws ResourceNotFoundException {
        Optional<VehicleResponse> vehicleResponse = vehicleService.findVehicleById(id);
        if (vehicleResponse.isEmpty()) {
            throw new ResourceNotFoundException("Veículo não encontrado!");
        }
        model.addAttribute("vehicleRequest", vehicleResponse.get());
        return "vehicle/edit";
    }

    /**
     * Atualiza um veículo existente.
     */
    @PostMapping("/update/{id}")
    public String updateVehicle(@PathVariable Long id, @ModelAttribute VehicleRequest vehicleRequest, Model model)
            throws ResourceNotFoundException, ResourceExistsException {
        VehicleResponse updatedVehicleResponse = vehicleService.updateVehicle(id, vehicleRequest);
        model.addAttribute("vehicle", updatedVehicleResponse);
        return "vehicle/detail";
    }

    /**
     * Remove um veículo.
     */
    @GetMapping("/delete/{id}")
    public String deleteVehicle(@PathVariable Long id) throws ResourceExistsException, ResourceNotFoundException {
        vehicleService.deleteVehicle(id);
        return "redirect:/vehicle";
    }

    /**
     * Exibe detalhes de um veículo pelo ID.
     */
    @GetMapping("/{id}")
    public String findVehicleById(@PathVariable Long id, Model model) throws ResourceNotFoundException {
        Optional<VehicleResponse> vehicleResponse = vehicleService.findVehicleById(id);
        if (vehicleResponse.isEmpty()) {
            throw new ResourceNotFoundException("Veículo não encontrado!");
        }
        model.addAttribute("vehicle", vehicleResponse.get());
        return "vehicle/detail";
    }

    /**
     * Exibe detalhes de um veículo pela placa.
     */
    @GetMapping("/plate/{plate}")
    public String getVehicleByLicensePlate(@PathVariable String plate, Model model) throws ResourceNotFoundException {
        VehicleResponse response = vehicleService.getByPlate(plate);
        model.addAttribute("vehicle", response);
        return "vehicle/detail";
    }

    /**
     * Lista todos os veículos disponíveis.
     */
    @GetMapping("/available")
    public String findAllVehicleAvailable(Model model) throws ResourceNotFoundException, ResourceDatabaseException {
        List<VehicleResponse> vehicleResponses = vehicleService.getAvailableVehicles();
        model.addAttribute("vehicles", vehicleResponses);
        return "vehicle/list";
    }
}