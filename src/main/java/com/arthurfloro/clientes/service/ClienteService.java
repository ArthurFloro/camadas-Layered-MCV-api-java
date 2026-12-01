package com.arthurfloro.clientes.service;

import com.arthurfloro.clientes.dto.ClienteRequest;
import com.arthurfloro.clientes.dto.ClienteResponse;
import com.arthurfloro.clientes.model.Cliente;
import com.arthurfloro.clientes.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new RegraNegocioException("E-mail já cadastrado");
        }
        if (repository.existsByCpf(request.cpf())) {
            throw new RegraNegocioException("CPF já cadastrado");
        }

        Cliente cliente = new Cliente(request.nome(), request.email(), request.cpf());
        Cliente salvo = repository.save(cliente);
        return ClienteResponse.fromEntity(salvo);
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return repository.findById(id)
                .map(ClienteResponse::fromEntity)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listarTodos() {
        return repository.findAll().stream()
                .map(ClienteResponse::fromEntity)
                .toList();
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        Cliente cliente = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + id));

        repository.findByEmail(request.email())
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(c -> {throw new RegraNegocioException("Email já utilizado por outro cliente");});

        repository.findByCpf(request.cpf())
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(c -> {throw new RegraNegocioException("CPF já utilizado por outro cliente");});

        cliente.setNome(request.nome());
        cliente.setEmail(request.email());
        cliente.setCpf(request.cpf());

        return ClienteResponse.fromEntity(repository.save(cliente));

    }

    @Transactional
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + id);
        }
        repository.deleteById(id);
    }

}
