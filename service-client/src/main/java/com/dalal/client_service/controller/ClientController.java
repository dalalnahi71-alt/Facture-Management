
package com.dalal.client_service.controller;

import com.dalal.client_service.entity.Client;
import com.dalal.client_service.service.ClientService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    // CREATE CLIENT
    @PostMapping
    public Client createClient(@RequestBody Client client) {
        return clientService.createClient(client);
    }

    // GET CLIENT BY ICE
    @GetMapping("/{ice}")
    public Client getClientByICE(@PathVariable("ice") Long ice) {
        return clientService.getClientByICE(ice);
    }

    // GET ALL CLIENTS
    @GetMapping
    public List<Client> getAllClients() {
        return clientService.getAllClients();
    }

    // UPDATE CLIENT BY ICE
    @PutMapping("/{ice}")
    public Client updateClient(
            @PathVariable("ice") Long ice,
            @RequestBody Client updatedClient) {

        return clientService.updateClient(ice, updatedClient);
    }

    // DELETE CLIENT BY ICE
    @DeleteMapping("/{ice}")
    public void deleteClient(@PathVariable("ice") Long ice) {
        clientService.deleteClient(ice);
    }
}
