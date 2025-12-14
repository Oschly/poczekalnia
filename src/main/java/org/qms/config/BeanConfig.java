package org.qms.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.qms.model.Patient;
import org.qms.pojo.response.user.PatientResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT);

        mapper.createTypeMap(Patient.class, PatientResponse.class)
                .addMapping(Patient::isSmsNotificationsEnabled, PatientResponse::setSmsNotificationsEnabled);

        return mapper;
    }
}
