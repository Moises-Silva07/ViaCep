package com.example.crud.service;

import com.example.crud.domain.address.Address;
import com.example.crud.domain.product.Product;
import com.example.crud.domain.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class AddressSearch {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ProductRepository productRepository;

    public AddressSearch(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Address findByCep(String cep) {
        String url = "https://viacep.com.br/ws/" + cep + "/json/";
        try {
            Address address = restTemplate.getForObject(url, Address.class);
            //  tratando cep errado
            if (address == null || address.getCep() == null) {
                return null; // CEP não existe
            }
            return address;
        } catch (Exception e) {
            //retornado vazio caso de erro
            System.out.println("Erro no cep insrido " + cep + ": " + e.getMessage());
            return null;
        }
    }

    public List<Address> searchAddress(String state, String city, String street) {
        String url = "https://viacep.com.br/ws/" + state + "/" + city + "/" + street + "/json/";
        Address[] response = restTemplate.getForObject(url, Address[].class);
        return response != null ? Arrays.asList(response) : List.of();
    }

    public boolean isProductAvailableAtCep(String cep, String productId) {
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isEmpty()) {
            return false;
        }

        Product product = optionalProduct.get();
        Address address = findByCep(cep);

        if (address == null || address.getLocalidade() == null) {
            return false;
        }

        return address.getLocalidade().equalsIgnoreCase(product.getDistributionCenter());
    }
}
