package tech.pacifici.graphmanager.controller

import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import tech.pacifici.graphmanager.dto.EdgeDTO
import tech.pacifici.graphmanager.dto.EdgeResponse
import tech.pacifici.graphmanager.dto.NodeTreeDTO
import tech.pacifici.graphmanager.exception.DuplicateResourceException
import tech.pacifici.graphmanager.model.tables.records.EdgeRecord
import tech.pacifici.graphmanager.services.GraphManagerService

class NodeManagerControllerApiTest {
    private lateinit var graphManagerService: GraphManagerService
    private lateinit var graphManagerControllerApi: GraphManagerControllerApi

    @BeforeEach
    fun setUp() {
        // Initialize the mocks before each test.
        graphManagerService = mock()
        graphManagerControllerApi = GraphManagerControllerApi(graphManagerService)
    }

    @Test
    fun `createEdge 201 on success`() {
        // Arrange
        val requestId = "test-request-id"
        val correlationId = "test-correlation-id"
        val fromId = 1
        val toId = 2
        val request = EdgeDTO(fromId = fromId, toId = toId)
        val edgeRecordMock = mock<EdgeRecord>()

        whenever(graphManagerService.findEdge(fromId, toId)).thenReturn(null)
        whenever(graphManagerService.createEdge(fromId, toId)).thenReturn(edgeRecordMock)
        whenever(edgeRecordMock.fromId).thenReturn(fromId)
        whenever(edgeRecordMock.toId).thenReturn(toId)

        // Act
        val response: ResponseEntity<EdgeResponse> = graphManagerControllerApi.createEdge(requestId, correlationId, request)

        // Assert
        Assertions.assertEquals(HttpStatus.CREATED, response.statusCode)
        Assertions.assertNotNull(response.body)
        Assertions.assertEquals(fromId, response.body?.fromId)
        Assertions.assertEquals(toId, response.body?.toId)

        // Verify that the service methods were called as expected.
        verify(graphManagerService, times(1)).findEdge(fromId, toId)
        verify(graphManagerService, times(1)).createEdge(fromId, toId)
    }

    @Test
    fun `createEdge should throw DuplicateResourceException`() {
        // Arrange
        val requestId = "test-request-id"
        val correlationId = "test-correlation-id"
        val fromId = 1
        val toId = 2
        val request = EdgeDTO(fromId = fromId, toId = toId)
        val existingEdgeRecord = mock<EdgeRecord>()

        // Mock the service call to return an existing edge.
        whenever(graphManagerService.findEdge(fromId, toId)).thenReturn(existingEdgeRecord)

        // Act & Assert
        assertThrows<DuplicateResourceException> {
            graphManagerControllerApi.createEdge(requestId, correlationId, request)
        }

        // Verify that createEdge was never called.
        verify(graphManagerService, times(1)).findEdge(fromId, toId)
        verify(graphManagerService, never()).createEdge(any(), any())
    }

    @Test
    fun `removeEdge should return HTTP 204 No Content`() {
        // Arrange
        val requestId = "test-request-id"
        val correlationId = "test-correlation-id"
        val fromId = 1
        val toId = 2

        whenever(graphManagerService.deleteEdge(fromId, toId)).thenReturn(1)
        val response: ResponseEntity<Void> = graphManagerControllerApi.removeEdge(requestId, correlationId, fromId, toId)

        // Assert
        Assertions.assertEquals(HttpStatus.NO_CONTENT, response.statusCode)

        // Verify that the service method was called.
        verify(graphManagerService, times(1)).deleteEdge(fromId, toId)
    }

    @Test
    fun `getEdgeTree should return a NodeTreeDto on success`() {
        // Arrange
        val requestId = "test-request-id"
        val correlationId = "test-correlation-id"
        val nodeId = 1
        val expectedNodeTree = NodeTreeDTO(id = nodeId, children = mutableListOf())

        // Mock the service call to return a NodeTreeDto.
        whenever(graphManagerService.getTreeByRootNode(nodeId)).thenReturn(expectedNodeTree)

        // Act
        val result: NodeTreeDTO = graphManagerControllerApi.getEdgeTree(requestId, correlationId, nodeId)

        // Assert
        Assertions.assertNotNull(result)
        Assertions.assertEquals(nodeId, result.id)
        Assertions.assertEquals(expectedNodeTree, result)

        // Verify that the service method was called.
        verify(graphManagerService, times(1)).getTreeByRootNode(nodeId)
    }
}
