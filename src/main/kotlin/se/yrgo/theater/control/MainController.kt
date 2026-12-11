package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.CheckAvailabilityBackingBean
import se.yrgo.theater.domain.Seat
import se.yrgo.theater.repository.SeatRepository
import se.yrgo.theater.service.BookingService
import se.yrgo.theater.service.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/helloworld")
    fun helloWorld(): String {
        return "helloworld"
    }

    @GetMapping("/")
    fun homePage(model: Model): String {
        val bean = CheckAvailabilityBackingBean()
        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
        model: Model
    ): String {

        val selectedSeat = theaterService.find(
            bean.selectedSeatNum,
            bean.selectedSeatRow
        )

        if (selectedSeat == null) {
            bean.result = "Seat not found"
        } else {
            val available = bookingService.isSeatFree(selectedSeat)

            bean.result = if (available) {
                "Seat is available"
            } else {
                "Seat is unavailable"
            }
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {
        if (seatRepository.count() == 0L) {
            seatRepository.saveAll(theaterService.seats)
        }
        return homePage(model)
    }
}