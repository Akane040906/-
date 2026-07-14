package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.Address;
import com.example.gpspringboot.repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/address")
public class AddressController {
    @Autowired private AddressRepository addressRepository;

    @GetMapping("/user/{userId}")
    public List<Address> getByUserId(@PathVariable Long userId) { return addressRepository.findByUserId(userId); }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Address addr) {
        // 如果用户是第一次添加地址，自动设为默认
        if (addressRepository.findByUserId(addr.getUserId()).isEmpty()) {
            addr.setIsDefault(true);
        }
        addressRepository.save(addr);
        return Map.of("success", true);
    }

    // 【新增】：设为默认地址功能
    @PostMapping("/setDefault")
    public Map<String, Object> setDefault(@RequestBody Map<String, Long> request) {
        Long addressId = request.get("id");
        Long userId = request.get("userId");
        List<Address> list = addressRepository.findByUserId(userId);

        for (Address a : list) {
            a.setIsDefault(a.getId().equals(addressId)); // 只有一个能为 true
        }
        addressRepository.saveAll(list);
        return Map.of("success", true, "message", "默认地址设置成功！");
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        addressRepository.deleteById(id);
        return Map.of("success", true);
    }
}