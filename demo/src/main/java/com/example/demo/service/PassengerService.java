package com.example.demo.service;

import com.example.demo.entity.City;
import com.example.demo.entity.User;
import com.example.demo.repository.CityRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PassengerService {

    private final CityRepository cityRepository;
    private final UserRepository userRepository;

    public PassengerService(CityRepository cityRepository, UserRepository userRepository) {
        this.cityRepository = cityRepository;
        this.userRepository = userRepository;
    }

    public User register(String name, String patronymic, String surname, String telephoneNum,
                         String passportSeries, String passportNumber, Integer residentCityId) {
        String givenNames = validate(name, "[\\p{L}]+(?:[ '\\-][\\p{L}]+)*", 100, "имя");
        givenNames += " " + validate(patronymic, "[\\p{L}]+(?:[ '\\-][\\p{L}]+)*", 100, "отчество");
        if (givenNames.length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Имя и отчество вместе должны занимать не более 100 символов");
        }
        String familyName = validate(surname, "[\\p{L}]+(?:[ '\\-][\\p{L}]+)*", 100, "фамилия");
        String phone = validate(telephoneNum, "\\+?[0-9][0-9 ()-]*", 20, "телефон");
        int digits = phone.replaceAll("[^0-9]", "").length();
        if (digits < 7 || digits > 15) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Телефон должен содержать от 7 до 15 цифр");
        }

        String series = validate(passportSeries, "[\\p{L}0-9]+", 9, "серия паспорта");
        String number = validate(passportNumber, "[0-9]+", 20, "номер паспорта");
        if (residentCityId == null || residentCityId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажи положительный residentCityId");
        }
        City city = cityRepository.findById(residentCityId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Город не найден"));

        try {
            return userRepository.save(new User(
                    givenNames, familyName, phone, series.toUpperCase(java.util.Locale.ROOT) + " " + number, city));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Данные пассажира конфликтуют с записью в базе", exception);
        }
    }

    private static String validate(String value, String pattern, int maxLength, String field) {
        String normalized = value == null ? "" : value.strip();
        if (normalized.length() > maxLength || !normalized.matches(pattern)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Проверь поле «" + field + "»");
        }
        return normalized;
    }
}
