package com.potatocc.compiler.controller;

import com.potatocc.compiler.compiler.CompilerPipeline;
import com.potatocc.compiler.dto.CompileRequest;
import com.potatocc.compiler.dto.CompileResult;

import org.springframework.web.bind.annotation.*;

/**
 * 编译控制器。
 * 接收源代码，返回编译流水线各阶段结果。
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CompileController {

    @PostMapping("/compile")
    public CompileResult compile(@RequestBody CompileRequest request) {
        CompilerPipeline pipeline = new CompilerPipeline();
        return pipeline.compile(request.getSourceCode());
    }
}
