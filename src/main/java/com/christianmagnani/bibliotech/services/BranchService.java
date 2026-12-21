package com.christianmagnani.bibliotech.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.christianmagnani.bibliotech.entities.Address;
import com.christianmagnani.bibliotech.entities.Branch;
import com.christianmagnani.bibliotech.exceptions.BadRequestException;
import com.christianmagnani.bibliotech.exceptions.NotFoundException;
import com.christianmagnani.bibliotech.payloads.AddressDTO;
import com.christianmagnani.bibliotech.payloads.BranchResponseDTO;
import com.christianmagnani.bibliotech.payloads.NewBranchDTO;
import com.christianmagnani.bibliotech.repositories.BranchRepository;

@Service
public class BranchService {

    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
    }

    public Page<BranchResponseDTO> findAll(int page, int size, String sortBy) {
        if (size > 50) size = 50;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        return branchRepository.findAll(pageable).map(this::toDTO);
    }

    public List<BranchResponseDTO> findByCity(String city) {
        return branchRepository.findByAddress_CityIgnoreCase(city).stream()
                .map(this::toDTO)
                .toList();
    }

    public Branch findById(UUID branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new NotFoundException(branchId));
    }

    public BranchResponseDTO findByIdAsDTO(UUID branchId) {
        return toDTO(findById(branchId));
    }

    public BranchResponseDTO save(NewBranchDTO body) {
        validateOpeningHours(body);

        if (branchRepository.existsByNameIgnoreCase(body.name()))
            throw new BadRequestException("Esiste già una sede chiamata '" + body.name() + "'");

        Branch created = new Branch(body.name(), toEntity(body.address()),
                body.phoneNumber(), body.email(), body.openingTime(), body.closingTime());
        return toDTO(branchRepository.save(created));
    }

    public BranchResponseDTO update(UUID branchId, NewBranchDTO body) {
        validateOpeningHours(body);
        Branch found = findById(branchId);

        if (!found.getName().equalsIgnoreCase(body.name())
                && branchRepository.existsByNameIgnoreCase(body.name()))
            throw new BadRequestException("Esiste già una sede chiamata '" + body.name() + "'");

        found.setName(body.name());
        found.setAddress(toEntity(body.address()));
        found.setPhoneNumber(body.phoneNumber());
        found.setEmail(body.email());
        found.setOpeningTime(body.openingTime());
        found.setClosingTime(body.closingTime());
        return toDTO(branchRepository.save(found));
    }

    public void delete(UUID branchId) {
        branchRepository.delete(findById(branchId));
    }

    // ---------- regole di business ----------

    private void validateOpeningHours(NewBranchDTO body) {
        if (!body.closingTime().isAfter(body.openingTime()))
            throw new BadRequestException(
                    "L'orario di chiusura deve essere successivo a quello di apertura");
    }

    // ---------- mapping ----------

    private Address toEntity(AddressDTO dto) {
        return new Address(dto.street(), dto.city(), dto.postalCode(), dto.province());
    }

    private AddressDTO toAddressDTO(Address address) {
        return new AddressDTO(address.getStreet(), address.getCity(),
                              address.getPostalCode(), address.getProvince());
    }

    private BranchResponseDTO toDTO(Branch branch) {
        return new BranchResponseDTO(branch.getId(), branch.getName(),
                toAddressDTO(branch.getAddress()), branch.getPhoneNumber(),
                branch.getEmail(), branch.getOpeningTime(), branch.getClosingTime());
    }
}