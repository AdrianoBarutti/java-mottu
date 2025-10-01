package com.mottu.app.http;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "viacep", url = "viacep.com.br/ws")
public interface viaCEP {

    @GetMapping("/{cep}/json/")
    String validaCep(@PathVariable String cep);
}