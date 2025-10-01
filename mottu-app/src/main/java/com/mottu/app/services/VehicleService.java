package com.mottu.app.services;

import com.mottu.app.dtos.requests.VehicleRequest;
import com.mottu.app.dtos.responses.VehicleResponse;
import com.mottu.app.entities.Category;
import com.mottu.app.entities.Vehicle;
import com.mottu.app.entities.ParkingSpot;
import com.mottu.app.enums.rent.RentStatus;
import com.mottu.app.enums.vehicle.StatusVehicle;
import com.mottu.app.exceptions.ResourceExistsException;
import com.mottu.app.exceptions.ResourceNotFoundException;
import com.mottu.app.repositories.CategoryRepository;
import com.mottu.app.repositories.ParkingSpotRepository;
import com.mottu.app.repositories.RentRepository;
import com.mottu.app.repositories.VehicleRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Serviço responsável pela lógica de negócio relacionada aos veículos.
 */
@Service
public class VehicleService {

    /**
     * Repositório de veículos.
     */
    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Repositório de categorias de veículos.
     */
    @Autowired
    private CategoryRepository categoryRepository;

    /**
     * Repositório de locações.
     */
    @Autowired
    private RentRepository rentRepository;

    /**
     * Repositório de vagas de estacionamento.
     */
    @Autowired
    private ParkingSpotRepository parkingSpotRepository;

    /**
     * Cria um novo veículo no sistema.
     *
     * @param vehicleRequest Dados do veículo a ser criado.
     * @return Resposta com os dados do veículo criado.
     * @throws ResourceExistsException   Se já existir um veículo com a mesma placa.
     * @throws ResourceNotFoundException Se a categoria informada não existir.
     */
    public VehicleResponse createVehicle(VehicleRequest vehicleRequest) throws ResourceExistsException, ResourceNotFoundException {
        Optional<Vehicle> existingVehicle = vehicleRepository.findByPlate(vehicleRequest.getPlate());
        if (existingVehicle.isPresent()) {
            throw new ResourceExistsException("Já existe um veículo cadastrado com essa placa.");
        }

        Category category = categoryRepository.findByName(vehicleRequest.getCategoryName())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        Vehicle vehicle = new Vehicle();
        BeanUtils.copyProperties(vehicleRequest, vehicle);
        vehicle.setCategory(category);
        vehicle.setRegistrationDate(LocalDate.now());
        vehicle.setStatusVehicle(StatusVehicle.AVAILABLE);

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        return new VehicleResponse(savedVehicle);
    }

    /**
     * Retorna todos os veículos cadastrados.
     *
     * @return Lista de respostas dos veículos.
     */
    public List<VehicleResponse> readAllVehicle() {
        List<Vehicle> vehicles = vehicleRepository.findAll();
        return vehicles.stream().map(VehicleResponse::new).collect(Collectors.toList());
    }

    /**
     * Atualiza os dados de um veículo.
     *
     * @param id             ID do veículo a ser atualizado.
     * @param vehicleRequest Dados atualizados do veículo.
     * @return Resposta com os dados do veículo atualizado.
     * @throws ResourceNotFoundException Se o veículo não for encontrado.
     * @throws ResourceExistsException   Se o veículo estiver com aluguel em curso.
     */
    public VehicleResponse updateVehicle(Long id, VehicleRequest vehicleRequest) throws ResourceNotFoundException, ResourceExistsException {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Veículo não encontrado"));

        List<RentStatus> activeStatuses = List.of(RentStatus.PENDING, RentStatus.IN_PROGRESS);

        if (rentRepository.existsByVehicleIdAndStatusIn(id, activeStatuses)) {
            throw new ResourceExistsException("veículo com aluguel em curso não pode ser editado.");
        }

        BeanUtils.copyProperties(vehicleRequest, vehicle, "id", "registrationDate");

        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        return new VehicleResponse(updatedVehicle);
    }

    /**
     * Aloca uma vaga disponível para o veículo informado.
     *
     * @param vehicleId ID do veículo.
     * @return Vaga alocada.
     * @throws ResourceNotFoundException Se veículo ou vaga não forem encontrados.
     */
    public ParkingSpot allocateParkingSpotToVehicle(Long vehicleId) throws ResourceNotFoundException {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Veículo não encontrado"));

        ParkingSpot spot = parkingSpotRepository.findFirstByIsOccupiedFalse()
                .orElseThrow(() -> new ResourceNotFoundException("Nenhuma vaga disponível"));

        spot.setVehicle(vehicle);
        spot.setOccupied(true);
        parkingSpotRepository.save(spot);

        vehicle.setParkingSpot(spot);
        vehicleRepository.save(vehicle);

        return spot;
    }

    /**
     * Exclui um veículo do sistema.
     *
     * @param id ID do veículo a ser excluído.
     * @throws ResourceExistsException   Se o veículo estiver com aluguel em curso.
     * @throws ResourceNotFoundException Se o veículo não for encontrado.
     */
    public void deleteVehicle(Long id) throws ResourceExistsException, ResourceNotFoundException {
        List<RentStatus> activeStatuses = List.of(RentStatus.PENDING, RentStatus.IN_PROGRESS);

        if (rentRepository.existsByVehicleIdAndStatusIn(id, activeStatuses)) {
            throw new ResourceExistsException("veículo com aluguel em curso não pode ser excluido.");
        }
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Veículo não encontrado"));

        vehicleRepository.deleteById(id);
    }

    /**
     * Busca um veículo pelo ID.
     *
     * @param id ID do veículo.
     * @return Optional contendo a resposta do veículo, se encontrado.
     */
    public Optional<VehicleResponse> findVehicleById(Long id) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findById(id);

        if (vehicleOptional.isPresent()) {
            Vehicle vehicle = vehicleOptional.get();
            return Optional.of(new VehicleResponse(vehicle));
        }

        return Optional.empty();
    }

    /**
     * Busca um veículo pela placa.
     *
     * @param plate Placa do veículo.
     * @return Resposta do veículo encontrado.
     * @throws ResourceNotFoundException Se o veículo não for encontrado.
     */
    public VehicleResponse getByPlate(String plate) throws ResourceNotFoundException {
        Vehicle vehicle = vehicleRepository.findByPlate(plate)
                .orElseThrow(() -> new ResourceNotFoundException("Veículo não encontrado com a placa: " + plate));

        return new VehicleResponse(vehicle);
    }

    /**
     * Retorna veículos disponíveis para locação.
     *
     * @return Lista de respostas dos veículos disponíveis.
     */
    public List<VehicleResponse> getAvailableVehicles() {
        List<RentStatus> activeStatuses = List.of(RentStatus.PENDING, RentStatus.IN_PROGRESS);
        List<Vehicle> availableVehicles = rentRepository.findRentedVehiclesByStatusInAndStatusVehicleAvailable(activeStatuses);

        return availableVehicles.stream().map(VehicleResponse::new).collect(Collectors.toList());
    }

    /**
     * Verifica se o veículo está disponível pelo ID.
     *
     * @param id ID do veículo.
     * @return true se disponível.
     * @throws ResourceExistsException Se o veículo estiver com locação em andamento ou pendente.
     */
    public boolean isVehicleAvailableById(Long id) throws ResourceExistsException {
        List<RentStatus> activeStatuses = List.of(RentStatus.IN_PROGRESS, RentStatus.PENDING);
        boolean isAvailable = vehicleRepository.isVehicleAvailable(id, activeStatuses, StatusVehicle.AVAILABLE);

        if (!isAvailable) {
            throw new ResourceExistsException("O veículo com ID: " + id + " possui locação em andamento, ou pendente");
        }
        return true;
    }
}
