package com.iub.posweb

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class PoswebApplication

fun main(args: Array<String>) {
    runApplication<PoswebApplication>(*args)
}
