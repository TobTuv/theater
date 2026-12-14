package se.yrgo.theater.domain

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "seats")
class Seat(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: Long? = null,
    val seatRow: Char,
    val num: Int,
    val price: BigDecimal,
    val description: String
) {
    override fun toString(): String = "Seat $seatRow-$num $$price ($description)"
}