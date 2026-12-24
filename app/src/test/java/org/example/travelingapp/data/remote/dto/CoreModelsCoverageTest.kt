package org.example.travelingapp.data.remote.dto

import org.example.travelingapp.data.local.entities.TransportEntity
import org.example.travelingapp.data.mapper.toEntities
import org.example.travelingapp.data.mapper.toTransport
import org.example.travelingapp.ui.screens.onboarding.PageData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreModelsCoverageTest {

    @Test
    fun requestModels_holdExpectedValues() {
        val frameworkRequest = FrameworkRequest(
            pageIndex = 2,
            pageSize = 20,
            orderBy = "name",
            orderByAsc = false
        )
        val userRequest = UserRequest().apply {
            pageIndex = 3
            pageSize = 15
            orderBy = "updatedAt"
            orderByAsc = true
        }
        val loginRequest = LoginRequest(username = "john", password = "123")
        val registerRequest = RegisterRequest(username = "mary", password = "abc")

        assertEquals(2, frameworkRequest.pageIndex)
        assertEquals(20, frameworkRequest.pageSize)
        assertEquals("name", frameworkRequest.orderBy)
        assertFalse(frameworkRequest.orderByAsc)
        assertEquals(3, userRequest.pageIndex)
        assertEquals(15, userRequest.pageSize)
        assertEquals("updatedAt", userRequest.orderBy)
        assertTrue(userRequest.orderByAsc)
        assertEquals("john", loginRequest.username)
        assertEquals("123", loginRequest.password)
        assertEquals("mary", registerRequest.username)
        assertEquals("abc", registerRequest.password)
    }

    @Test
    fun responseModels_computeSuccessFromErrors() {
        val loginDto = LoginDto(userId = "id-1", token = "token-1")
        val registerDto = RegisterDto(isRegistered = true)
        val validationError = ValidationError(fields = listOf("email"), message = "Invalid email")

        val okResponse = FrameworkResponse(
            data = loginDto,
            count = 1,
            errors = emptyList()
        )
        val errorResponse = FrameworkResponse<LoginDto>(
            data = null,
            count = 0,
            errors = listOf(validationError)
        )
        val listResponse = FrameworkListResponse(
            data = listOf(registerDto),
            count = 1,
            errors = emptyList()
        )

        assertTrue(okResponse.success)
        assertFalse(errorResponse.success)
        assertTrue(listResponse.success)
        assertEquals("Invalid email", errorResponse.errors.first().message)
    }

    @Test
    fun specializedResponses_andDtos_areMutableAsExpected() {
        val loginResponse = LoginResponse().apply {
            data = LoginDto(userId = "u-1", token = "tk-1")
        }
        val registerResponse = RegisterResponse().apply {
            data = RegisterDto(isRegistered = true)
        }
        val userListResponse = UserListResponse().apply {
            data = listOf(
                UserDto(
                    id = "id-2",
                    username = "Mary",
                    email = "mary@mail.com",
                    updatedAt = 22L
                )
            )
        }

        assertEquals("u-1", loginResponse.data?.userId)
        assertTrue(registerResponse.data?.isRegistered == true)
        assertEquals(1, userListResponse.data.size)
    }

    @Test
    fun entityAndMapperModels_coverDefaultsAndTransformations() {
        val transportEntity = TransportEntity(name = "Bike", imageRes = 10, price = "9")
        val mappedTransport = transportEntity.toTransport()
        val usersResponse = UserListResponse().apply {
            data = listOf(
                UserDto("1", "A", "a@mail.com", 4L),
                UserDto(null, null, null, 5L)
            )
        }
        val entities = usersResponse.toEntities()

        assertEquals(0, transportEntity.id)
        assertEquals("Bike", mappedTransport.name)
        assertEquals(10, mappedTransport.imageRes)
        assertEquals("9", mappedTransport.price)
        assertEquals("1", entities[0].id)
        assertEquals("", entities[1].id)
        assertEquals("", entities[1].username)
    }

    @Test
    fun remoteAndDomainModels_holdExpectedValues() {
        val pagination = Pagination(
            currentPage = 1,
            pageGroup = "A",
            nextPageStartIndex = 20,
            nextPageNumber = 2,
            nextPageGroup = "B"
        )
        val pageData = PageData(
            image = 3,
            tag = "Atlas",
            step = "Discover",
            title = "T",
            titleAccent = "A",
            desc = "D"
        )

        assertEquals(1, pagination.currentPage)
        assertEquals("A", pagination.pageGroup)
        assertEquals(3, pageData.image)
        assertEquals("Atlas", pageData.tag)
        assertEquals("Discover", pageData.step)
        assertEquals("T", pageData.title)
        assertEquals("A", pageData.titleAccent)
        assertEquals("D", pageData.desc)
        val dto = ResponseDto()
        assertEquals(ResponseDto::class, dto::class)
    }
}
