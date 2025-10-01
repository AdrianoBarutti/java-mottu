package com.mottu.app.services;

import com.mottu.app.dtos.requests.ClientRequest;
import com.mottu.app.dtos.responses.ClientResponse;
import com.mottu.app.entities.Client;
import com.mottu.app.enums.client.PersonType;
import com.mottu.app.enums.rent.RentStatus;
import com.mottu.app.exceptions.*;
import com.mottu.app.http.viaCEP;
import com.mottu.app.repositories.ClientRepository;
import com.mottu.app.repositories.RentRepository;
import com.mottu.app.utils.JWTUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Serviço responsável pela lógica de negócio relacionada aos clientes.
 */
@Service
public class ClientService {

    /**
     * Repositório de clientes.
     */
    @Autowired
    private ClientRepository clientRepository;

    /**
     * Repositório de locações.
     */
    @Autowired
    private RentRepository rentRepository;

    /**
     * Serviço para validação de CEP.
     */
    @Autowired
    private viaCEP viaCEP;

    /**
     * Cria um novo cliente no sistema.
     *
     * @param clientRequest Dados do cliente a ser criado.
     * @return Resposta com os dados do cliente criado.
     * @throws ResourceDatabaseException Se ocorrer erro no banco de dados.
     * @throws ResourceExistsException   Se já existir um cliente com o mesmo CPF.
     * @throws ResourceNotFoundException Se o CEP for inválido ou não encontrado.
     */
    public ClientResponse createClient(ClientRequest clientRequest) throws ResourceDatabaseException, ResourceExistsException, ResourceNotFoundException {
        Optional<Client> client = clientRepository.findByCpf(clientRequest.getCpf());

        if (client.isPresent()) {
            throw new ResourceExistsException("já existe um cliente com esse documento.");
        }

        try {
            viaCEP.validaCep(clientRequest.getCep());
        } catch (Exception e) {
            throw new ResourceNotFoundException("CEP não encontrado ou é invalido.");
        }

        Client newClient = new Client();
        BeanUtils.copyProperties(clientRequest, newClient);

        if (clientRequest.getDateBirth() != null) {
            newClient.setDateBirth(java.sql.Date.valueOf(clientRequest.getDateBirth()));
        }
        newClient.setRegistration(LocalDate.now());

        clientRepository.save(newClient);

        return new ClientResponse(newClient);
    }

    /**
     * Lista todos os clientes cadastrados.
     *
     * @return Lista de respostas dos clientes.
     */
    public List<ClientResponse> listAllClients() {
        List<Client> clients = clientRepository.findAll();
        return clients.stream().map(ClientResponse::new).collect(Collectors.toList());
    }

    /**
     * Atualiza os dados de um cliente.
     *
     * @param id            ID do cliente a ser atualizado.
     * @param clientRequest Dados atualizados do cliente.
     * @return Resposta com os dados do cliente atualizado.
     * @throws ResourceNotFoundException Se o cliente não for encontrado.
     * @throws ResourceDatabaseException Se ocorrer erro no banco de dados.
     */
    public ClientResponse updateClient(Long id, ClientRequest clientRequest) throws ResourceNotFoundException, ResourceDatabaseException {
        Client existingClient = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));

        try {
            viaCEP.validaCep(clientRequest.getCep());
        } catch (Exception e) {
            throw new ResourceNotFoundException("CEP não encontrado ou é invalido.");
        }

        BeanUtils.copyProperties(clientRequest, existingClient, "id", "registration");

        if (clientRequest.getDateBirth() != null) {
            existingClient.setDateBirth(java.sql.Date.valueOf(clientRequest.getDateBirth()));
        }
        existingClient.setRegistration(LocalDate.now());

        clientRepository.save(existingClient);

        return new ClientResponse(existingClient);
    }

    /**
     * Exclui um cliente do sistema, anonimiza dados sensíveis se for pessoa física.
     *
     * @param id ID do cliente a ser excluído.
     * @throws ResourceNotFoundException               Se o cliente não for encontrado.
     * @throws ResourceDatabaseException               Se ocorrer erro no banco de dados.
     * @throws ResourceClientHasActiveRentalsException Se o cliente possuir aluguéis ativos.
     */
    public void deleteClient(Long id) throws ResourceNotFoundException, ResourceDatabaseException, ResourceClientHasActiveRentalsException {
        ClientResponse clientResponse = findClientById(id);

        if (hasActiveRentals(id)) {
            throw new ResourceClientHasActiveRentalsException("Não é possível remover o cliente com ID " + id + " porque ele possui aluguéis ativos.");
        }

        Client client = new Client();
        BeanUtils.copyProperties(clientResponse, client);

        if (client.getId() != null) {
            clientRepository.deleteById(client.getId());
        } else {
            throw new ResourceNotFoundException("Cliente não encontrado com o ID: " + id);
        }

        if (client.getPersonType() == PersonType.PF) {
            client.setNaturalPersonName(JWTUtils.generateToken(client.getNaturalPersonName()));
            client.setCpf(JWTUtils.generateToken(client.getCpf()));
        }

        client.setEmail(JWTUtils.generateToken(client.getEmail()));
        client.setCep(JWTUtils.generateToken(client.getCep()));
        client.setEndereco(JWTUtils.generateToken(client.getEndereco()));

        clientRepository.save(client);
    }

    /**
     * Busca um cliente pelo ID.
     *
     * @param id ID do cliente.
     * @return Resposta do cliente encontrado.
     * @throws ResourceNotFoundException Se o cliente não for encontrado.
     * @throws ResourceDatabaseException Se ocorrer erro no banco de dados.
     */
    public ClientResponse findClientById(Long id) throws ResourceNotFoundException, ResourceDatabaseException {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));

        return new ClientResponse(client);
    }

    /**
     * Verifica se o cliente possui aluguéis ativos.
     *
     * @param clientId ID do cliente.
     * @return true se possuir aluguéis ativos, false caso contrário.
     */
    private boolean hasActiveRentals(Long clientId) {
        List<RentStatus> activeStatuses = List.of(RentStatus.PENDING, RentStatus.IN_PROGRESS);
        return rentRepository.existsActiveRentByClientId(clientId, activeStatuses);
    }

    /**
     * Verifica se o cliente está disponível para nova locação.
     *
     * @param id ID do cliente.
     * @return true se disponível.
     * @throws ResourceDatabaseException   Se ocorrer erro no banco de dados.
     * @throws ResourceNotFoundException   Se o cliente não for encontrado.
     * @throws ResourceBadRequestException Se o cliente possuir aluguel pendente.
     */
    public boolean clientAvailable(Long id) throws ResourceDatabaseException, ResourceNotFoundException, ResourceBadRequestException {
        ClientResponse client = findClientById(id);

        if (client.personType() == PersonType.PF) {
            Date currentDate = new Date();

            if (hasActiveRentals(client.id())) {
                throw new ResourceBadRequestException("O cliente possui aluguel pendente!");
            }
        }

        return true;
    }
}