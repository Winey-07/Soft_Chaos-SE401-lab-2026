package edu.itc.shop_rest.api;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

import edu.itc.shop_rest.api.dto.ReviewDto;
import edu.itc.shop_rest.domain.Product;
import edu.itc.shop_rest.domain.Review;
import edu.itc.shop_rest.domain.ReviewRepository;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReviewResource {

    private final Product product;
    private final ReviewRepository reviewRepo;

    public ReviewResource(
        Product product,
        ReviewRepository reviewRepo
    ) {
        this.product = product;
        this.reviewRepo = reviewRepo;
    }

    @GET
    public List<Review> list() {

        return reviewRepo.findByProductId(product.id());
    }

    @POST
    public Response create(
        @Valid @NotNull ReviewDto dto,
        @Context UriInfo uriInfo
    ) {

        Review review = new Review(
            0,
            product.id(),
            dto.getStars(),
            dto.getAuthor(),
            dto.getText()
        );

        Review saved = reviewRepo.save(review);

        URI location = uriInfo.getAbsolutePathBuilder()
            .path(Long.toString(saved.id()))
            .build();

        return Response.created(location)
            .entity(saved)
            .build();
    }
}