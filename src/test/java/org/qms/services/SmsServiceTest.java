package org.qms.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.stubbing.Answer;
import org.mockito.junit.jupiter.MockitoExtension;
import org.qms.exception.SmsApiException;
import pl.smsapi.api.SmsFactory;
import pl.smsapi.api.response.SendStatusResponse;
import pl.smsapi.exception.SmsapiException;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmsServiceTest {

    @Mock
    private SmsFactory smsFactory;

    @Test
    void sendSingleSms_wrapsSmsapiException() throws Exception {
        SmsService service = new SmsService(smsFactory);

        Method actionSendMethod = SmsFactory.class.getMethod("actionSend");
        Class<?> actionType = actionSendMethod.getReturnType();


        Object actionMock = mock((Class) actionType, (Answer<Object>) invocation -> {
            Method m = invocation.getMethod();
            if ("execute".equals(m.getName())) {
                throw new SmsapiException("api error");
            }
            return invocation.getMock();
        });

        doReturn(actionMock).when(smsFactory).actionSend();

        assertThrows(SmsApiException.class, () -> service.sendSingleSms("123", "hello"));
    }

    @Test
    void sendSingleSms_success_returnsResponse() throws Exception {
        SmsService service = new SmsService(smsFactory);

        SendStatusResponse fakeResp = mock(SendStatusResponse.class);

        Method actionSendMethod = SmsFactory.class.getMethod("actionSend");
        Class<?> actionType = actionSendMethod.getReturnType();

        Object actionMock = mock((Class) actionType, (Answer<Object>) invocation -> {
            Method m = invocation.getMethod();
            if ("execute".equals(m.getName())) {
                return fakeResp;
            }
            return invocation.getMock();
        });

        doReturn(actionMock).when(smsFactory).actionSend();

        SendStatusResponse resp = service.sendSingleSms("123", "hello");
        assertSame(fakeResp, resp);
    }
}
