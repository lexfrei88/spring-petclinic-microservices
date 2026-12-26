package org.springframework.samples.petclinic.visits.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.samples.petclinic.visits.model.Visit;
import org.springframework.samples.petclinic.visits.model.VisitRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import static java.util.Arrays.asList;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VisitResource.class)
@ActiveProfiles("test")
class VisitResourceTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    VisitRepository visitRepository;

    @Test
    void shouldFetchVisits() throws Exception {
        given(visitRepository.findByPetIdIn(asList(111, 222)))
            .willReturn(
                asList(
                    Visit.VisitBuilder.aVisit()
                        .id(1)
                        .petId(111)
                        .build(),
                    Visit.VisitBuilder.aVisit()
                        .id(2)
                        .petId(222)
                        .build(),
                    Visit.VisitBuilder.aVisit()
                        .id(3)
                        .petId(222)
                        .build()
                )
            );

        mvc.perform(get("/pets/visits?petId=111,222"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].id").value(1))
            .andExpect(jsonPath("$.items[1].id").value(2))
            .andExpect(jsonPath("$.items[2].id").value(3))
            .andExpect(jsonPath("$.items[0].petId").value(111))
            .andExpect(jsonPath("$.items[1].petId").value(222))
            .andExpect(jsonPath("$.items[2].petId").value(222));
    }

    private Visit visitOn(int id, String day) {
        return Visit.VisitBuilder.aVisit().id(id).petId(7)
            .date(java.sql.Date.valueOf(day)).build();
    }

    private void givenVisits() {
        given(visitRepository.findByPetId(7)).willReturn(
            asList(visitOn(1, "2026-01-01"), visitOn(2, "2026-02-01"), visitOn(3, "2026-03-01")));
    }

    @Test
    void noParamsReturnsAll() throws Exception {
        givenVisits();
        mvc.perform(get("/owners/1/pets/7/visits")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void rangeIsInclusive() throws Exception {
        givenVisits();
        mvc.perform(get("/owners/1/pets/7/visits?from=2026-01-01&to=2026-02-01")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void sameDayBoundary() throws Exception {
        givenVisits();
        mvc.perform(get("/owners/1/pets/7/visits?from=2026-02-01&to=2026-02-01")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].id").value(2));
    }

    @Test
    void fromAfterToIs400() throws Exception {
        mvc.perform(get("/owners/1/pets/7/visits?from=2026-03-01&to=2026-01-01")).andExpect(status().isBadRequest());
    }

    @Test
    void invalidDateIs400() throws Exception {
        mvc.perform(get("/owners/1/pets/7/visits?from=2026-13-40")).andExpect(status().isBadRequest());
    }

    @Test
    void zeroVisitsIsEmptyArray() throws Exception {
        given(visitRepository.findByPetId(8)).willReturn(asList());
        mvc.perform(get("/owners/1/pets/8/visits")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }
}
