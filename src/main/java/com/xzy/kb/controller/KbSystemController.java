package com.xzy.kb.controller;

import com.xzy.kb.common.ResultVO;
import com.xzy.kb.service.DatabaseCheckService;
import com.xzy.kb.vo.DatabaseCheckVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * System diagnostic endpoints.
 */
@RestController
@RequestMapping("/api/kb")
public class KbSystemController {

    private final DatabaseCheckService databaseCheckService;

    public KbSystemController(DatabaseCheckService databaseCheckService) {
        this.databaseCheckService = databaseCheckService;
    }

    /**
     * Check whether the configured datasource can execute a simple query.
     */
    @GetMapping("/database/check")
    public ResultVO<DatabaseCheckVO> checkDatabase() {
        return ResultVO.success(databaseCheckService.check());
    }
}
