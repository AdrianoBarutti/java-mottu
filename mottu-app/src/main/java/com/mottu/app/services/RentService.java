package com.mottu.app.services;

import com.mottu.app.dtos.requests.rent.RentRequestCreate;
import com.mottu.app.dtos.requests.rent.RentRequestUpdate;
import com.mottu.app.dtos.requests.rent.RentalRequestClose;
import com.mottu.app.dtos.responses.rent.CloseRentalResponse;
import com.mottu.app.dtos.responses.rent.RentCreateResponse;
import com.mottu.app.dtos.responses.rent.RentResponse;
import com.mottu.app.dtos.responses.rent.RentResponseUpdate;
import com.mottu.app.entities.*;
import com.mottu.app.entities.rent.Rent;
import com.mottu.app.enums.rent.RentStatus;
import com.mottu.app.enums.accident.Severity;
import com.mottu.app.enums.vehicle.StatusVehicle;
import com.mottu.app.exceptions.ResourceBadRequestException;
import com.mottu.app.exceptions.ResourceDatabaseException;
import com.mottu.app.exceptions.ResourceExistsException;
import com.mottu.app.exceptions.ResourceNotFoundException;
import com.mottu.app.repositories.AccidentRepository;
import com.mottu.app.repositories.ClientRepository;
import com.mottu.app.repositories.RentRepository;
import com.mottu.app.repositories.VehicleRepository;
import com.mottu.app.utils.AuthUtil;
import jakarta.transaction.Transactional;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class responsible for managing rental operations.
 * Provides methods for creating, reading, updating, and deleting rentals,
 * as well as handling rental-specific business logic.
 */
@Service
public class RentService {

    @Autowired
    ClientService clientService;

    @Autowired
    VehicleService vehicleService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private RentRepository rentRepository;

    @Autowired
    private AccidentRepository accidentRepository;

    /**
     * Creates a new rental.
     *
     * @param rentRequestCreate The rental creation request containing rental details.
     * @return RentCreateResponse containing the created rental details.
     * @throws ResourceBadRequestException if there is an issue with the request.
     */
    public RentCreateResponse createRent(RentRequestCreate rentRequestCreate) throws ResourceBadRequestException {
        try {
            clientService.clientAvailable(rentRequestCreate.getClient_id());
            vehicleService.isVehicleAvailableById(rentRequestCreate.getVehicle_id());

            String user = authUtil.getAuthenticatedUsername();
            Client client = clientRepository.findById(rentRequestCreate.getClient_id())
                    .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado"));
            Vehicle vehicle = vehicleRepository.findById(rentRequestCreate.getVehicle_id())
                    .orElseThrow(() -> new ResourceNotFoundException("Veiculo não encontrado"));

            Rent rent = new Rent();
            BeanUtils.copyProperties(rentRequestCreate, rent);

            rent.setUser(user);
            rent.setClient(client);
            rent.setVehicle(vehicle);

            rent.setKmInitial(vehicle.getCurrentKm());
            rent.setDailyRate(vehicle.getDailyRate());
            rent.setStatus(RentStatus.IN_PROGRESS);
            rent.setExpectedCompletionDate(rent.getStartDate().plusDays(rent.getTotalDays()));

            rent.setTotalValue(vehicle.getDailyRate() * rent.getTotalDays());

            rent = rentRepository.save(rent);

            return new RentCreateResponse(rent);

        } catch (ResourceNotFoundException | ResourceDatabaseException | ResourceExistsException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves all rentals.
     *
     * @return A list of RentResponse objects representing all rentals.
     * @throws ResourceDatabaseException if there is an issue accessing the database.
     */
    @Transactional
    public List<RentResponse> readAllRent() throws ResourceDatabaseException {
        List<Rent> rents = rentRepository.findAll();
        return rents.stream().map(RentResponse::new).collect(Collectors.toList());
    }

    /**
     * Updates an existing rental.
     *
     * @param id                The ID of the rental to update.
     * @param rentRequestUpdate The rental update request containing updated details.
     * @return RentResponseUpdate containing the updated rental details.
     * @throws ResourceBadRequestException if there is an issue with the request.
     */
    @Transactional
    public RentResponseUpdate updateRent(Long id, RentRequestUpdate rentRequestUpdate) throws ResourceBadRequestException {
        Optional<Rent> rentOpt = rentRepository.findById(id);
        Rent updatedRent = rentOpt.get();
        BeanUtils.copyProperties(rentRequestUpdate, updatedRent, "id");
        updatedRent.setUpdate_at(LocalDate.now());
        Rent savedRent = rentRepository.save(updatedRent);

        return new RentResponseUpdate(savedRent);
    }

    /**
     * Deletes a rental by its ID.
     *
     * @param id The ID of the rental to delete.
     * @throws ResourceDatabaseException if there is an issue accessing the database.
     */
    @Transactional
    public void deleteRent(Long id) throws ResourceDatabaseException {
        rentRepository.deleteById(id);
    }

    /**
     * Finds a rental by its ID.
     *
     * @param id The ID of the rental to find.
     * @return An Optional containing the RentResponse if found, or empty if not found.
     * @throws ResourceNotFoundException if the rental is not found.
     */
    @Transactional
    public Optional<RentResponse> findRentById(Long id) throws ResourceNotFoundException {
        return rentRepository.findById(id)
                .map(RentResponse::new);
    }

    /**
     * Finds all rentals associated with a specific client ID.
     *
     * @param id The client ID.
     * @return A list of RentResponse objects representing the client's rentals.
     * @throws ResourceNotFoundException if the client is not found.
     * @throws ResourceDatabaseException if there is an issue accessing the database.
     */
    @Transactional
    public List<RentResponse> findAllRentByClientId(Long id) throws ResourceNotFoundException, ResourceDatabaseException {
        clientService.findClientById(id);
        List<Rent> rents = rentRepository.findByClientId(id);
        return rents.stream()
                .map(RentResponse::new)
                .collect(Collectors.toList());
    }

    /**
     * Closes a rental by updating its status and related details.
     *
     * @param id                 The ID of the rental to close.
     * @param rentalRequestClose The request containing details for closing the rental.
     * @return CloseRentalResponse containing the closed rental details and penalties.
     * @throws ResourceNotFoundException if the rental is not found.
     */
    @Transactional
    public CloseRentalResponse closeRental(Long id, RentalRequestClose rentalRequestClose) throws ResourceNotFoundException {
        Rent rent = rentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aluguel não encontrado!"));

        if (rent.getStatus() == RentStatus.COMPLETED) {
            throw new RuntimeException("Não é possível finalizar um aluguel já concluído");
        } else {
            rent.setStatus(RentStatus.COMPLETED);
        }

        Vehicle vehicle = rent.getVehicle();
        vehicle.setCurrentKm(rentalRequestClose.kmFinal());

        rent.setKmFinal(rentalRequestClose.kmFinal());
        rent.setFinishedDate(rentalRequestClose.finishedDate());

        if (rentalRequestClose.restrictions() != null) {
            rent.getRestrictions().clear();
            rent.getRestrictions().addAll(rentalRequestClose.restrictions());
            rent.setStatus(RentStatus.PENDING);
        }

        if (rentalRequestClose.accident() != null) {
            Accident accident = new Accident();
            BeanUtils.copyProperties(rentalRequestClose.accident(), accident);
            accidentRepository.save(accident);

            if (rentalRequestClose.accident().getSeverity() == Severity.HIGH
                    || rentalRequestClose.accident().getSeverity() == Severity.MEDIUM) {
                vehicle.setStatusVehicle(StatusVehicle.UNAVAILABLE);
                vehicleRepository.save(vehicle);
            }
            rent.setStatus(RentStatus.PENDING);
        }

        Double totalPenalty = calculatePenalty(rent);
        rent.setTotalValue(finalCalculate(rent, totalPenalty));

        return new CloseRentalResponse(rent, totalPenalty);
    }

    /**
     * Calculates the final total value of a rental, including penalties.
     *
     * @param rent         The rental for which the total value is calculated.
     * @param totalPenalty The total penalty amount.
     * @return The final total value of the rental.
     */
    private Double finalCalculate(Rent rent, Double totalPenalty) {
        return (rent.getDailyRate() * rent.getTotalDays()) + totalPenalty;
    }

    /**
     * Calculates the penalty for a rental based on delays.
     *
     * @param rent The rental for which the penalty is calculated.
     * @return The calculated penalty amount.
     */
    private Double calculatePenalty(Rent rent) {
        if (rent.getExpectedCompletionDate() != null && rent.getFinishedDate() != null) {
            long daysBetween = ChronoUnit.DAYS.between(rent.getExpectedCompletionDate(), rent.getFinishedDate());

            if (daysBetween != 0) {
                Double daily = rent.getVehicle().getDailyRate();
                Category category = rent.getVehicle().getCategory();
                Double percent = 0.0;
                Double mora = daily * 0.01;

                for (DelayPenalty penalty : category.getDelayPenalties()) {
                    if (penalty.getDays() >= daysBetween) {
                        percent = penalty.getPercentage() / 100.0;
                    }
                }

                return ((daily + (daily * percent)) * daysBetween) * mora;
            }
            return 0.0;
        }
        return 0.0;
    }
}
