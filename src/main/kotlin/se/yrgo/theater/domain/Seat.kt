package se.yrgo.theater.domain

import jakarta.persistence.*

@Entity
@Table(name = "seats")
class Seat(
    var seatRow: Char = 'A',
    var num: Int = 0,
    var price: Double = 0.0,
    var description: String = "",

    @field:Id
    @field:GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
)