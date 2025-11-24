package com.translator.resource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import com.translator.model.TranslationRequest;
import com.translator.model.TranslationResponse;
import com.translator.service.AIService;
import com.translator.service.AIServiceFactory;

@Path("/translator")
public class TranslatorResource {
    
    @GET
    @Path("/test")
    @Produces(MediaType.TEXT_PLAIN)
    public String test() {
        return "Translator API is running!";
    }


    @POST
    @Path("/translate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response translate(TranslationRequest request) {
        try {
            
            if (request == null || request.getText() == null || request.getText().trim().isEmpty()) {
                TranslationResponse errorResponse = new TranslationResponse();
                errorResponse.setSuccess(false);
                errorResponse.setError("Text cannot be empty");
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(errorResponse)
                              .build();
            }
            
            AIService aiService = AIServiceFactory.getService();
            String translation = aiService.translateToDarija(request.getText());
            
            TranslationResponse response = new TranslationResponse(
                request.getText(), 
                translation
            );
            response.setSuccess(true);
            
            System.out.println("Used service: " + aiService.getServiceName());
            
            return Response.ok(response).build();
            
        } catch (Exception e) {
            e.printStackTrace();
            TranslationResponse errorResponse = new TranslationResponse();
            errorResponse.setSuccess(false);
            errorResponse.setError("Translation failed: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(errorResponse)
                          .build();
        }
    }


    @POST
    @Path("/translate/{service}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response translateWithService(
            @PathParam("service") String serviceName,
            TranslationRequest request) {
        try {
            if (request == null || request.getText() == null || request.getText().trim().isEmpty()) {
                TranslationResponse errorResponse = new TranslationResponse();
                errorResponse.setSuccess(false);
                errorResponse.setError("Text cannot be empty");
                return Response.status(Response.Status.BAD_REQUEST)
                              .entity(errorResponse)
                              .build();
            }
            
            AIService aiService = AIServiceFactory.getService(serviceName);
            String translation = aiService.translateToDarija(request.getText());
            
            TranslationResponse response = new TranslationResponse(
                request.getText(), 
                translation
            );
            response.setSuccess(true);
            
            System.out.println("Used service: " + aiService.getServiceName());
            
            return Response.ok(response).build();
            
        } catch (IllegalArgumentException e) {
            TranslationResponse errorResponse = new TranslationResponse();
            errorResponse.setSuccess(false);
            errorResponse.setError(e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity(errorResponse)
                          .build();
        } catch (Exception e) {
            e.printStackTrace();
            TranslationResponse errorResponse = new TranslationResponse();
            errorResponse.setSuccess(false);
            errorResponse.setError("Translation failed: " + e.getMessage());
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                          .entity(errorResponse)
                          .build();
        }
    }
    /**
     * Lister les services disponibles
     */
    @GET
    @Path("/services")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAvailableServices() {
        String[] services = {"groq", "deepseek", "gemini"};
        return Response.ok(services).build();
    }
}