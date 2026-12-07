export const usePlaces = () => {

    /**
     * Clears cached `useAsyncData` entries containing place data, so pages refetch after create/update/delete.
     * Covers "places", "place-{id}…" and the person map entries ("person-{id}-origin-places", "…-emigration-place").
     */
    const clearPlaceData = () =>
        clearNuxtData((key) => key.startsWith("place") || key.includes("-place"));

    /**
     * Removes `undefined`, `null` and empty-string values so they are not sent as query parameters.
     * @param params query parameters
     * @returns copy of `params` without empty values
     */
    const cleanQuery = (params: object = {}): Record<string, unknown> =>
        Object.fromEntries(
            Object.entries(params).filter(([, value]) => value !== undefined && value !== null && value !== "")
        );

    /**
     * `GET` places as a `FeatureCollection` (GeoJSON view), optionally filtered by name and georeferencing.
     * Use it with the `useAsyncData` key "places", which is cleared after create/update/delete.
     * @param params optional filters `name` and `has-geodata`
     * @returns Promise resolving to a {@link FeatureCollection} of places, sorted by id
     */
    const fetchGeoJson = async (params?: FilterPlace): Promise<FeatureCollection> => {
        return await $fetch<FeatureCollection>("/api/places", {
            query: { ...cleanQuery(params), view: "geojson" },
        });
    };

    /**
     * `GET` a page of places (paginated view), optionally filtered and sorted. All filters are optional.
     * @param params filters plus `page`, `size` and `sort`
     * @returns Promise resolving to a {@link Page} of {@link PlaceDTO} objects
     */
    const fetchPaginated = async (params?: FilterPlace): Promise<Page<PlaceDTO>> => {
        return await $fetch<Page<PlaceDTO>>("/api/places", {
            query: { ...cleanQuery(params), view: "paginated" },
        });
    };

    /**
     * `GET` lightweight place previews matching the given filters (flat view), sorted by name.
     * At least one filter is required.
     * @param params filters, optionally `sort`
     * @returns Promise resolving to a list of {@link PlacePreviewDTO} objects
     */
    const filter = async (params: FilterPlace): Promise<PlacePreviewDTO[]> => {
        return await $fetch<PlacePreviewDTO[]>("/api/places", {
            query: { ...cleanQuery(params), view: "flat" },
        });
    };

    /**
     * `GET` a single place by id as GeoJSON `Feature`.
     * Use it with the `useAsyncData` key "place-{id}-details".
     * @param id place id
     * @returns Promise resolving to the place {@link Feature}
     */
    const fetchById = async (id: number): Promise<Feature> => {
        return await $fetch<Feature>(`/api/places/${id}`);
    };

    /**
     * `POST` a new place and clear cached place data.
     * @param payload place as GeoJSON `Feature`
     * @returns Promise resolving to the created place {@link Feature}
     */
    const create = async (payload: Partial<Feature>): Promise<Feature> => {
        const data = await $fetch<Feature>("/api/places", { method: "POST", body: payload });
        clearPlaceData();
        return data;
    };

    /**
     * `PUT` an existing place and clear cached place data.
     * @param id place id
     * @param payload place as GeoJSON `Feature`
     * @returns Promise resolving to the updated place {@link Feature}
     */
    const update = async (id: number, payload: Partial<Feature>): Promise<Feature> => {
        const data = await $fetch<Feature>(`/api/places/${id}`, { method: "PUT", body: payload });
        clearPlaceData();
        return data;
    };

    /**
     * `DELETE` a place by id and clear cached place data.
     * @param id place id
     */
    const deleteById = async (id: number): Promise<void> => {
        await $fetch(`/api/places/${id}`, { method: "DELETE" });
        clearPlaceData();
    };

    /**
     * `GET` a page of the place register: places with their related persons or citizenship entries,
     * sorted by name and optionally filtered by real or alternative place name.
     * Use it with the `useAsyncData` key "place-register-{type}", which is cleared after create/update/delete.
     * @param params Register type, name filter and paging.
     * @returns A page of places with their entries.
     */
    const getPlaceRegister = async <T>(params: FilterRegister): Promise<Page<RegisterEntry<T>>> => {
        return await $fetch<Page<RegisterEntry<T>>>("/api/places/register", { query: params });
    };

    return {
        fetchGeoJson,
        fetchPaginated,
        filter,
        fetchById,
        create,
        update,
        deleteById,
        getPlaceRegister,
    };
};
