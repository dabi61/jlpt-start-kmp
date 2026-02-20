package codes.jlpt.start.features.learning.data.mapper

import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressOperationMapperTest {
    @Test
    fun code201_meansCreated() {
        assertEquals(true, ProgressOperationMapper.createdFromMetaCode(201))
    }

    @Test
    fun code200_meansUpdated() {
        assertEquals(false, ProgressOperationMapper.createdFromMetaCode(200))
    }
}
