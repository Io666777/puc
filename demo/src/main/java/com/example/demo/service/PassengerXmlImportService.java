package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.xml.PassengerXml;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import java.io.ByteArrayInputStream;
import java.net.URL;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.xml.sax.SAXException;

@Service
public class PassengerXmlImportService {

    private final PassengerService passengerService;
    private final JAXBContext context;
    private final Schema schema;

    public PassengerXmlImportService(PassengerService passengerService) throws JAXBException, SAXException {
        this.passengerService = passengerService;
        context = JAXBContext.newInstance(PassengerXml.class);
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        URL resource = Objects.requireNonNull(
                PassengerXmlImportService.class.getResource("/examples/passenger.xsd"));
        schema = factory.newSchema(resource);
    }

    public User importPassenger(byte[] xml) {
        PassengerXml passenger;
        try {
            passenger = readPassenger(xml);
        } catch (JAXBException | XMLStreamException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "XML пассажира не соответствует passenger.xsd", exception);
        }

        return passengerService.register(
                passenger.getName(), passenger.getPatronymic(), passenger.getSurname(),
                passenger.getTelephoneNum(), passenger.getPassportSeries(),
                passenger.getPassportNumber(), passenger.getResidentCityId());
    }

    private PassengerXml readPassenger(byte[] xml) throws JAXBException, XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        XMLStreamReader reader = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
        try {
            Unmarshaller unmarshaller = context.createUnmarshaller();
            unmarshaller.setSchema(schema);
            PassengerXml passenger = unmarshaller.unmarshal(reader, PassengerXml.class).getValue();
            while (reader.hasNext()) {
                reader.next();
            }
            return passenger;
        } finally {
            reader.close();
        }
    }
}
