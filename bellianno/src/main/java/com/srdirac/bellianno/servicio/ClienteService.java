package com.srdirac.bellianno.servicio;

import com.srdirac.bellianno.dto.ClienteListadoDto;
import com.srdirac.bellianno.repositorio.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ClienteListadoDto> listarConPedidos() {
        return clienteRepository.listarConPedidos();
    }
}
