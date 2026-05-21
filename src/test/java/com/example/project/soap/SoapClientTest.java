package com.example.project.soap;

import jakarta.xml.soap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SoapClientTest {

    private SoapClient soapClient;

    @BeforeEach
    void setUp() {
        soapClient = new SoapClient();
    }

    @Test
    void callSoap_returnsValidSoapResponse_whenConnectionSucceeds() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);

        doNothing().when(mockResponse).writeTo(any());

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);
            when(mockFactory.createConnection()).thenReturn(mockConnection);
            when(mockConnection.call(any(SOAPMessage.class), eq("http://192.168.0.100:90/iclock/WebAPIService.asmx")))
                    .thenReturn(mockResponse);

            SOAPMessage result = soapClient.callSoap("2024-01-01", "2024-01-31");

            assertNotNull(result);
            assertSame(mockResponse, result);
            verify(mockConnection).call(any(SOAPMessage.class), eq("http://192.168.0.100:90/iclock/WebAPIService.asmx"));
        }
    }

    @Test
    void callSoap_callsCorrectSoapUrl() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);

        doNothing().when(mockResponse).writeTo(any());

        ArgumentCaptor<Object> urlCaptor = ArgumentCaptor.forClass(Object.class);

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);
            when(mockFactory.createConnection()).thenReturn(mockConnection);
            when(mockConnection.call(any(SOAPMessage.class), urlCaptor.capture())).thenReturn(mockResponse);

            soapClient.callSoap("2024-01-01", "2024-01-31");

            assertEquals("http://192.168.0.100:90/iclock/WebAPIService.asmx", urlCaptor.getValue());
        }
    }

    @Test
    void callSoap_throwsException_whenConnectionFails() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);
            when(mockFactory.createConnection()).thenReturn(mockConnection);
            when(mockConnection.call(any(SOAPMessage.class), any()))
                    .thenThrow(new SOAPException("Connection refused"));

            assertThrows(SOAPException.class, () -> soapClient.callSoap("2024-01-01", "2024-01-31"));
        }
    }

    @Test
    void callSoap_throwsException_whenFactoryCreationFails() throws Exception {
        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance)
                    .thenThrow(new SOAPException("Factory unavailable"));

            assertThrows(SOAPException.class, () -> soapClient.callSoap("2024-01-01", "2024-01-31"));
        }
    }

    @Test
    void callSoap_buildsRequestWithCorrectDateRange() throws Exception {
        SOAPConnectionFactory mockFactory = mock(SOAPConnectionFactory.class);
        SOAPConnection mockConnection = mock(SOAPConnection.class);
        SOAPMessage mockResponse = mock(SOAPMessage.class);

        doNothing().when(mockResponse).writeTo(any());

        ArgumentCaptor<SOAPMessage> requestCaptor = ArgumentCaptor.forClass(SOAPMessage.class);

        try (MockedStatic<SOAPConnectionFactory> factoryStatic = mockStatic(SOAPConnectionFactory.class)) {
            factoryStatic.when(SOAPConnectionFactory::newInstance).thenReturn(mockFactory);
            when(mockFactory.createConnection()).thenReturn(mockConnection);
            when(mockConnection.call(requestCaptor.capture(), any())).thenReturn(mockResponse);

            soapClient.callSoap("2024-03-01", "2024-03-31");

            SOAPMessage capturedRequest = requestCaptor.getValue();
            assertNotNull(capturedRequest);

            SOAPBody body = capturedRequest.getSOAPBody();
            assertNotNull(body);

            String bodyContent = body.getTextContent();
            assertTrue(bodyContent.contains("2024-03-01 00:00:00"));
            assertTrue(bodyContent.contains("2024-03-31 23:59:59"));
        }
    }

    @Test
    void