package ru.netology.delivery;

import com.codeborne.selenide.Condition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Selenide.*;

class CardDeliveryTest {

    private String generateDate(int plusDays) {
        return LocalDate.now()
                .plusDays(plusDays)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }

    private void clearAndTypeDate(String date) {
        var dateInput = $("[data-test-id=date] input");
        dateInput.click();
        dateInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        dateInput.sendKeys(Keys.chord(Keys.COMMAND, "a"), Keys.BACK_SPACE);
        dateInput.setValue(date);
    }

    @BeforeEach
    void setUp() {
        open("http://localhost:9999");
    }

    @Test
    void shouldOrderCardByDirectInput() {
        String planningDate = generateDate(3);

        $("[data-test-id=city] input").setValue("Казань");
        clearAndTypeDate(planningDate);
        $("[data-test-id=name] input").setValue("Иван Петров-Водкин");
        $("[data-test-id=phone] input").setValue("+79991234567");
        $("[data-test-id=agreement]").click();
        $$("button.button").findBy(Condition.text("Забронировать")).click();

        $("[data-test-id=notification]")
                .shouldBe(Condition.visible, Duration.ofSeconds(15))
                .shouldHave(Condition.text("Встреча успешно забронирована на " + planningDate));
    }

    @Test
    void shouldOrderCardUsingAutocompleteAndCalendar() {
        LocalDate currentDate = LocalDate.now();
        LocalDate targetDate = currentDate.plusDays(7);
        String formattedTargetDate = targetDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

        $("[data-test-id=city] input").setValue("Ка");
        $$(".menu-item").findBy(Condition.text("Казань")).click();

        $("[data-test-id=date] .icon").click();

        int monthsDiff = (targetDate.getYear() - currentDate.getYear()) * 12
                + (targetDate.getMonthValue() - currentDate.getMonthValue());
        for (int i = 0; i < monthsDiff; i++) {
            $(".calendar__arrow_direction_right").click();
        }

        $$(".calendar__day")
                .findBy(Condition.exactText(String.valueOf(targetDate.getDayOfMonth())))
                .click();

        $("[data-test-id=name] input").setValue("Анна Смирнова");
        $("[data-test-id=phone] input").setValue("+79161234567");
        $("[data-test-id=agreement]").click();
        $$("button.button").findBy(Condition.text("Забронировать")).click();

        $("[data-test-id=notification]")
                .shouldBe(Condition.visible, Duration.ofSeconds(15))
                .shouldHave(Condition.text("Встреча успешно забронирована на " + formattedTargetDate));
    }
}
