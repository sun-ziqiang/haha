package com.linxian.demo;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Demo Service。示范 Controller-Service-Repository 三层分层，
 * 后续业务模块（account/product/order/payment）按此范式扩展。
 */
@Service
public class DemoService {

    private final DemoRepository demoRepository;

    public DemoService(DemoRepository demoRepository) {
        this.demoRepository = demoRepository;
    }

    public List<Demo> findAll() {
        return demoRepository.findAll();
    }
}
