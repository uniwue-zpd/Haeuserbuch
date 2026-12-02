export const useCitizenships = () => {

    /**
     * Clears cached `useAsyncData` entries containing citizenship data, so pages refetch after create/update/delete.
     * Includes the naturalization/guarantor entries cached on person pages.
     */
    const clearCitizenshipData = () =>
        clearNuxtData(
            (key) =>
            key.startsWith("citizenship")
            || key.endsWith("-naturalization")
            || key.endsWith("-guarantor")
        );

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
     * `GET` a page of citizenship entries (paginated view), optionally filtered and sorted. All filters are optional.
     * @param params filters plus `page`, `size` and `sort`
     * @returns Promise resolving to a {@link Page} of {@link CitizenshipOverviewDTO} objects
     */
    const fetchPaginated = async (params?: FilterCitizenship): Promise<Page<CitizenshipOverviewDTO>> => {
        return await $fetch<Page<CitizenshipOverviewDTO>>("/api/citizenships", {
            query: { ...cleanQuery(params), view: "paginated" },
        });
    };

    /**
     * `GET` a single citizenship entry by id.
     * @param id citizenship id
     * @returns Promise resolving to the {@link CitizenshipDTO}
     */
    const fetchById = async (id: number): Promise<CitizenshipDTO> => {
        return await $fetch<CitizenshipDTO>(`/api/citizenships/${id}`);
    };

    /**
     * `GET` lightweight citizenship previews matching the given filters (flat view). At least one filter is required.
     * @param params filters, optionally `sort`
     * @returns Promise resolving to a list of {@link CitizenshipPreviewDTO} objects
     */
    const filter = async (params: FilterCitizenship): Promise<CitizenshipPreviewDTO[]> => {
        return await $fetch<CitizenshipPreviewDTO[]>("/api/citizenships", {
            query: { ...cleanQuery(params), view: "flat" },
        });
    };

    /**
     * `GET` identified origin places of the naturalized persons matching the given filters, as GeoJSON.
     * @param params the same filters as {@link fetchPaginated} (paging params are ignored)
     * @returns Promise resolving to a {@link MigrationFeatureCollection}; properties hold `id`, `realName` and `count`
     */
    const fetchImmigrationGeoJson = async (params?: FilterCitizenship): Promise<MigrationFeatureCollection> => {
        return await $fetch<MigrationFeatureCollection>("/api/citizenships/migration", {
            query: { ...cleanQuery(params), type: "immigration", view: "geojson" },
        });
    };

    /**
     * `GET` a page of full-text search results over citizenship entries.
     * @param params search query plus paging params
     * @returns Promise resolving to a {@link Page} of {@link CitizenshipFullTextResult} objects
     */
    const searchFullText = async (params: SearchCitizenshipFullText): Promise<Page<CitizenshipFullTextResult>> => {
        return await $fetch<Page<CitizenshipFullTextResult>>("/api/citizenships/fulltextsearch", { query: params });
    };

    /**
     * `POST` a new citizenship entry.
     * @param payload citizenship data
     * @returns Promise resolving to the created {@link CitizenshipDTO}
     */
    const create = async (payload: Partial<CitizenshipDTO>): Promise<CitizenshipDTO> => {
        const data = await $fetch<CitizenshipDTO>("/api/citizenships", { method: "POST", body: payload });
        clearCitizenshipData();
        return data;
    };

    /**
     * `PUT` an updated citizenship entry.
     * @param id citizenship id
     * @param payload citizenship data
     * @returns Promise resolving to the updated {@link CitizenshipDTO}
     */
    const update = async (id: number, payload: Partial<CitizenshipDTO>): Promise<CitizenshipDTO> => {
        const data = await $fetch<CitizenshipDTO>(`/api/citizenships/${id}`, { method: "PUT", body: payload });
        clearCitizenshipData();
        return data;
    };

    /**
     * `DELETE` a citizenship entry by id.
     * @param id citizenship id
     * @returns Promise resolving once the entry is deleted
     */
    const deleteById = async (id: number): Promise<void> => {
        await $fetch(`/api/citizenships/${id}`, { method: "DELETE" });
        clearCitizenshipData();
    };

    return {
        fetchPaginated,
        fetchById,
        filter,
        fetchImmigrationGeoJson,
        searchFullText,
        create,
        update,
        deleteById
    };
};
