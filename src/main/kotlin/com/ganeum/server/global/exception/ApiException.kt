package com.ganeum.server.global.exception

class ApiException(val code: ErrorCode) : RuntimeException(code.name)
