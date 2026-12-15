export const useWeapons = () => {

    /**
     * Clears cached `useAsyncData` entries containing weapon data, so pages refetch after create/update/delete.
     * Covers "weapons", "weapon-{id}-…" and the person entries, which embed the weapon category.
     */
    const clearWeaponData = () =>
        clearNuxtData(
            (key) =>
            key === "weapons"
            || key.startsWith("weapon-")
            || key.startsWith("person")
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
     * `GET` a page of weapons (paginated view), optionally filtered and sorted. All filters are optional.
     * Use it with the `useAsyncData` key "weapons", which is cleared after create/update/delete.
     * @param params filters plus `page`, `size` and `sort`
     * @returns Promise resolving to a {@link Page} of {@link WeaponDTO} objects
     */
    const fetchPaginated = async (params?: FilterWeapon): Promise<Page<WeaponDTO>> => {
        return await $fetch<Page<WeaponDTO>>("/api/weapons", {
            query: { ...cleanQuery(params), view: "paginated" },
        });
    };

    /**
     * `GET` a single weapon by id.
     * Use it with the `useAsyncData` key "weapon-{id}-details".
     * @param id weapon id
     * @returns Promise resolving to the {@link WeaponDTO}
     */
    const fetchById = async (id: number): Promise<WeaponDTO> => {
        return await $fetch<WeaponDTO>(`/api/weapons/${id}`);
    };

    /**
     * `GET` lightweight weapon previews matching the given filters (flat view), sorted by name.
     * At least one filter is required.
     * @param params filters, optionally `sort`
     * @returns Promise resolving to a list of {@link WeaponPreviewDTO} objects
     */
    const filter = async (params: FilterWeapon): Promise<WeaponPreviewDTO[]> => {
        return await $fetch<WeaponPreviewDTO[]>("/api/weapons", {
            query: { ...cleanQuery(params), view: "flat" },
        });
    };

    /**
     * `GET` a page of the weapon register: weapons with their persons or citizenship entries.
     * Use it with the `useAsyncData` key "weapon-register-{type}".
     * @param params register type, optional name filter plus `page` and `size`
     * @returns Promise resolving to a {@link Page} of {@link RegisterEntry} objects
     */
    const getWeaponRegister = async <T>(params: FilterRegister): Promise<Page<RegisterEntry<T>>> => {
        return await $fetch<Page<RegisterEntry<T>>>("/api/weapons/register", { query: cleanQuery(params) });
    };

    /**
     * `POST` a new weapon.
     * @param payload weapon data
     * @returns Promise resolving to the created {@link WeaponDTO}
     */
    const create = async (payload: Partial<WeaponDTO>): Promise<WeaponDTO> => {
        const data = await $fetch<WeaponDTO>("/api/weapons", { method: "POST", body: payload });
        clearWeaponData();
        return data;
    };

    /**
     * `PUT` an updated weapon.
     * @param id weapon id
     * @param payload weapon data
     * @returns Promise resolving to the updated {@link WeaponDTO}
     */
    const update = async (id: number, payload: Partial<WeaponDTO>): Promise<WeaponDTO> => {
        const data = await $fetch<WeaponDTO>(`/api/weapons/${id}`, { method: "PUT", body: payload });
        clearWeaponData();
        return data;
    };

    /**
     * `DELETE` a weapon by id. Fails with `409` if the weapon is still assigned to persons.
     * @param id weapon id
     * @returns Promise resolving once the weapon is deleted
     */
    const deleteById = async (id: number): Promise<void> => {
        await $fetch(`/api/weapons/${id}`, { method: "DELETE" });
        clearWeaponData();
    };

    return {
        fetchPaginated,
        fetchById,
        filter,
        getWeaponRegister,
        create,
        update,
        deleteById
    };
};
