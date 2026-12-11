package se.yrgo.theater

import se.yrgo.theater.domain.Seat
import java.math.BigDecimal


class Theater {

    private val hiddenSeats = mutableListOf<Seat>()

    constructor() {

        fun getPrice(row: Int, num: Int): Double {
            return when {
                row >= 14 -> 14.50
                num <= 3 || num >= 34 -> 16.50
                row == 1 -> 21.0
                else -> 18.0
            }

        }

        fun getDescription(row: Int, num: Int): String {
            return when {
                row == 15 -> "Back Row"
                row == 14 -> "Cheaper Seat"
                num <= 3 || num >= 34 -> "Restricted View"
                row <= 2 -> "Best View"
                else -> "Standard Seat"
            }
        }

        for (row in 1..15) {
            for (num in 1..36) {
                Seat(
                    seatRow = 'A' + (row - 1),
                    num = num,
                    price = getPrice(row, num),
                    description = getDescription(row, num)
                )
            }
        }
    }

    val seats
        get() = hiddenSeats.toList()

}
