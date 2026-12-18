
package com.dalal.client_service.service;

import com.dalal.client_service.entity.Client;
import com.dalal.client_service.repository.ClientRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    // CREATE CLIENT
    public Client createClient(Client client) {

        if (clientRepository.existsByICE(client.getICE())) {
            throw new RuntimeException("ICE already exists");
        }

        if (clientRepository.existsByEmail(client.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (clientRepository.existsByRaisonSocial(client.getRaisonSocial())) {
            throw new RuntimeException("Raison sociale already exists");
        }

        return clientRepository.save(client);
    }

    // GET ALL CLIENTS
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    // GET CLIENT BY ICE
    public Client getClientByICE(Long ice) {

        return clientRepository.findByICE(ice)
                .orElseThrow(() ->
                        new RuntimeException("Client not found with ICE: " + ice));
    }

    // UPDATE CLIENT
    public Client updateClient(Long ice, Client updatedClient) {

        Client existingClient = getClientByICE(ice);

        if (!existingClient.getICE().equals(updatedClient.getICE())
                && clientRepository.existsByICE(updatedClient.getICE())) {
            throw new RuntimeException("ICE already exists");
        }

        if (!existingClient.getEmail().equals(updatedClient.getEmail())
                && clientRepository.existsByEmail(updatedClient.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        if (!existingClient.getRaisonSocial().equals(updatedClient.getRaisonSocial())
                && clientRepository.existsByRaisonSocial(updatedClient.getRaisonSocial())) {
            throw new RuntimeException("Raison sociale already exists");
        }

        existingClient.setICE(updatedClient.getICE());
        existingClient.setName(updatedClient.getName());
        existingClient.setEmail(updatedClient.getEmail());
        existingClient.setRaisonSocial(updatedClient.getRaisonSocial());
        existingClient.setAdresse(updatedClient.getAdresse());

        return clientRepository.save(existingClient);
    }

    // DELETE CLIENT
    public void deleteClient(Long ice) {

        Client client = getClientByICE(ice);

        clientRepository.delete(client);
    }
}
