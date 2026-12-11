package se.yrgo.theater.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import se.yrgo.theater.domain.Seat

@Repository
interface SeatRepository : JpaRepository<Seat, Long> {
    fun findBySeatRowAndNum(seatRow: Char, seatNum: Int): Seat?

    fun findBySeatRow(seatRow: Char): List<Seat>
}