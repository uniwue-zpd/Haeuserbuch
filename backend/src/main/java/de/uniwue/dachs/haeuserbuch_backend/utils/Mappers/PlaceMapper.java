package de.uniwue.dachs.haeuserbuch_backend.utils.Mappers;

import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.Feature;
import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.FeatureCollection;
import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.MigrationPlaceProperties;
import de.uniwue.dachs.haeuserbuch_backend.DTO.Migration.MigrationPlaceDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.PlaceProperties;
import de.uniwue.dachs.haeuserbuch_backend.DTO.GeoJsonDTO.PointGeometry;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PlaceDTO;
import de.uniwue.dachs.haeuserbuch_backend.DTO.PreviewDTO.PlacePreviewDTO;
import de.uniwue.dachs.haeuserbuch_backend.model.Place;
import de.uniwue.dachs.haeuserbuch_backend.repository.PlaceRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static de.uniwue.dachs.haeuserbuch_backend.utils.PostGIS.GeometryUtils.*;

@Component
public class PlaceMapper {
    private final PlaceRepository placeRepository;

    public PlaceMapper(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    /**
     * Existing {@link Place} referenced by the given preview; a preview without id creates a new place
     * from its names (behavior of the person form).
     */
    public Place PreviewDTOToPlace(PlacePreviewDTO placePreviewDTO) {
        if (placePreviewDTO == null) {
            return null;
        } if (placePreviewDTO.getId() != null) {
            return placeRepository.findById(placePreviewDTO.getId()).orElse(null);
        } else {
            Place place = new Place();
            place.setRealName(placePreviewDTO.getRealName());
            place.setAltNames(placePreviewDTO.getAltNames());
            placeRepository.save(place);
            return place;
        }
    }

    public List<Place> PreviewDTOsToPlaces(List<PlacePreviewDTO> placePreviewDTOs) {
        if (placePreviewDTOs == null) return null;
        return placePreviewDTOs.stream().map(this::PreviewDTOToPlace).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public PlaceDTO PlaceToDTO(Place place) {
        if (place == null) {
            return null;
        }
        PlaceDTO placeDTO = new PlaceDTO();
        placeDTO.setId(place.getId());
        placeDTO.setRealName(place.getRealName());
        placeDTO.setAltNames(place.getAltNames() != null ? new HashSet<>(place.getAltNames()) : new HashSet<>());
        placeDTO.setInternalNotes(place.getInternalNotes());
        placeDTO.setGeneralNotes(place.getGeneralNotes());
        placeDTO.setCreatedBy(place.getCreatedBy());
        placeDTO.setCreatedDate(place.getCreatedDate());
        placeDTO.setLastModifiedBy(place.getLastModifiedBy());
        placeDTO.setLastModifiedDate(place.getLastModifiedDate());
        return placeDTO;
    }

    public PlacePreviewDTO PlaceToPreviewDTO(Place place) {
        if (place == null) {
            return null;
        }
        PlacePreviewDTO placePreviewDTO = new PlacePreviewDTO();
        placePreviewDTO.setId(place.getId());
        placePreviewDTO.setRealName(place.getRealName());
        placePreviewDTO.setAltNames(place.getAltNames());
        return placePreviewDTO;
    }

    public List<PlacePreviewDTO> PlacesToPreviewDTOs(List<Place> places) {
        if (places == null) return null;
        return places.stream().map(this::PlaceToPreviewDTO).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public Place FeatureToPlace(Feature feature) {
        Place place = new Place();
        if (feature.getProperties() != null) {
            if (feature.getProperties() instanceof PlaceProperties properties) {
                place.setRealName(properties.getRealName());
                place.setAltNames(properties.getAltNames());
                place.setInternalNotes(properties.getInternalNotes());
                place.setGeneralNotes(properties.getGeneralNotes());
            } else {
                throw new IllegalArgumentException("Unsupported properties type");
            }
        }
        if (feature.getGeometry() != null) {
            if (feature.getGeometry() instanceof PointGeometry) {
                List<Double> coordinates = ((PointGeometry) feature.getGeometry()).getCoordinates();
                place.setCoordinates(createPoint(coordinates));
            } else {
                throw new IllegalArgumentException("Unsupported geometry type");
            }
        }
        return place;
    }

    public Feature PlaceToFeature(Place place) {
        Feature feature = new Feature();
        PlaceProperties properties = new PlaceProperties();
        feature.setId(place.getId());
        properties.setRealName(place.getRealName());
        properties.setAltNames(place.getAltNames());
        properties.setInternalNotes(place.getInternalNotes());
        properties.setGeneralNotes(place.getGeneralNotes());
        properties.setCreatedDate(place.getCreatedDate());
        properties.setCreatedBy(place.getCreatedBy());
        properties.setLastModifiedDate(place.getLastModifiedDate());
        properties.setLastModifiedBy(place.getLastModifiedBy());
        feature.setProperties(properties);
        if (place.getCoordinates() != null) {
            PointGeometry geometry = new PointGeometry();
            geometry.setCoordinates(convertPoint(place.getCoordinates()));
            feature.setGeometry(geometry);
        }
        return feature;
    }

    /** GeoJSON feature of a migration place: point geometry plus name and number of linked persons */
    public Feature PlaceToMigrationFeature(Place place, long count) {
        Feature feature = new Feature();
        MigrationPlaceProperties properties = new MigrationPlaceProperties();
        feature.setId(place.getId());
        properties.setId(place.getId());
        properties.setRealName(place.getRealName());
        properties.setCount(count);
        feature.setProperties(properties);
        if (place.getCoordinates() != null) {
            PointGeometry geometry = new PointGeometry();
            geometry.setCoordinates(convertPoint(place.getCoordinates()));
            feature.setGeometry(geometry);
        }
        return feature;
    }

    public MigrationPlaceDTO PlaceToMigrationDTO(Place place, long count) {
        return new MigrationPlaceDTO(place.getId(), place.getRealName(), count);
    }

    /**
     * GeoJSON collection of migration places, keeping the order of {@code counts}.
     * Places without coordinates are left out, since they cannot be drawn.
     * @param counts place -> number of persons
     */
    public FeatureCollection PlaceCountsToMigrationFeatureCollection(Map<Place, Long> counts) {
        FeatureCollection featureCollection = new FeatureCollection();
        featureCollection.setFeatures(counts.entrySet().stream()
                .filter(entry -> entry.getKey().getCoordinates() != null)
                .map(entry -> PlaceToMigrationFeature(entry.getKey(), entry.getValue()))
                .toList());
        return featureCollection;
    }

    /**
     * Flat list of migration places (also places without coordinates), keeping the order of {@code counts}.
     * @param counts place -> number of persons
     */
    public List<MigrationPlaceDTO> PlaceCountsToMigrationDTOs(Map<Place, Long> counts) {
        return counts.entrySet().stream()
                .map(entry -> PlaceToMigrationDTO(entry.getKey(), entry.getValue()))
                .toList();
    }
}
