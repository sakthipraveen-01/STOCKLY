package com.stockly.backend.service;

import com.stockly.backend.exception.ResourceNotFoundException;
import com.stockly.backend.model.Supplier;
import com.stockly.backend.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found with ID: " + id));
    }

    @Transactional
    public Supplier createSupplier(Supplier request) {
        Supplier supplier = new Supplier();
        applyFields(supplier, request);
        return supplierRepository.save(supplier);
    }

    @Transactional
    public Supplier updateSupplier(Long id, Supplier request) {
        Supplier existing = getSupplierById(id);
        applyFields(existing, request);
        return supplierRepository.save(existing);
    }

    @Transactional
    public void deleteSupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new ResourceNotFoundException("Supplier not found with ID: " + id);
        }
        supplierRepository.deleteById(id);
    }

    private void applyFields(Supplier target, Supplier request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Supplier name is required");
        }
        target.setName(request.getName().trim());
        target.setEmail(request.getEmail() == null ? null : request.getEmail().trim());
        target.setPhone(request.getPhone() == null ? null : request.getPhone().trim());
    }
}
